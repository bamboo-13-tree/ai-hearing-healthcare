"""Sequential training on deterministic synthetic features, isolated from service data."""
import hashlib
import io
import json
import random
import socket
import time
from datetime import date, timedelta
import joblib
import numpy as np
import pandas as pd
import requests
import sklearn
from sklearn.cluster import KMeans
from sklearn.ensemble import IsolationForest
from sklearn.metrics import silhouette_score
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import StandardScaler
from python.machine_learning.supervised.contracts import TRAINING, MODELS, SCHEMA_VERSION, DATASET_VERSION
from .contracts import CONFIG, PATTERN, ENVIRONMENT, ABNORMAL, ENV_NAMES, TIME_NAMES, validate_features


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def synthetic_rows(kind):
    rng = np.random.default_rng(42)
    for subject in range(100):
        for index in range(4):
            day = date(2026, 8, 1) + timedelta(days=index * 31)
            row = dict(sample_id=f"sample-{subject:03}-{index}", subject_key=f"synthetic-{subject:03}",
                       device_key=f"synthetic-device-{subject:03}", observed_at=f"{day}T12:00:00+09:00",
                       data_source="SYNTHETIC", dataset_version=DATASET_VERSION)
            if kind == PATTERN:
                center = [-5, 0, 8][subject % 3]
                row.update({f"change_{hz}_db": float(np.round(rng.normal(center, 2.5), 2)) for hz in (500, 1000, 2000, 4000)})
                row.update(elapsed_days=int(rng.integers(30, 181)), ear_side=("LEFT", "RIGHT")[index % 2])
            elif kind == ENVIRONMENT:
                ratios = rng.dirichlet(([12, 3, 2, 2], [3, 12, 3, 2], [2, 3, 12, 2])[subject % 3])
                minutes = float(np.round(rng.uniform(120, 600), 2))
                days = int(rng.integers(21, 31)); known = float(rng.uniform(.81, 1))
                row.update(avg_daily_usage_minutes=minutes, **{f"{name}_usage_ratio": float(value) for name, value in zip(ENV_NAMES, ratios)},
                           observation_days=days, known_environment_minutes=minutes * days * known, known_environment_ratio=known,
                           period_start=str(day - timedelta(days=30)), period_end=str(day))
            else:
                baseline_minutes = float(rng.uniform(180, 600)); baseline_sessions = float(rng.uniform(1, 5))
                baseline_ratios = rng.dirichlet([5, 5, 4, 1])
                spread = 200 if index == 3 and subject % 3 == 0 else 40
                target_minutes = float(np.clip(baseline_minutes + rng.normal(0, spread), 1, 1440))
                target_sessions = max(1, round(baseline_sessions + rng.normal(0, spread / 70)))
                target_ratios = rng.dirichlet(np.maximum(baseline_ratios * (3 if spread == 200 else 80), .1))
                row.update(usage_minutes_delta=target_minutes-baseline_minutes, session_count_delta=target_sessions-baseline_sessions,
                           **{f"{name}_ratio_delta": float(value) for name, value in zip(TIME_NAMES, target_ratios-baseline_ratios)},
                           baseline_days=int(rng.integers(21, 31)), target_date=str(day))
            yield row


def evaluate(kind, pipeline, frame):
    predicted = pipeline.predict(frame)
    counts = {str(int(key)): int(value) for key, value in zip(*np.unique(predicted, return_counts=True))}
    if kind == ABNORMAL:
        cases = [{"features": frame.iloc[i].to_dict(), "prediction": int(predicted[i])}
                 for i in [int(np.argmin(pipeline.decision_function(frame))), int(np.argmax(pipeline.decision_function(frame)))]]
        return {"normal_count": counts.get("1", 0), "anomaly_count": counts.get("-1", 0), "cases": cases}
    scaled = pipeline.named_steps["preprocessing"].transform(frame)
    score = float(silhouette_score(scaled, predicted)) if 1 < len(counts) < len(frame) else None
    return {"silhouette_score": score, "cluster_counts": counts}


def train(kind):
    csv_name, version, filename, fields, *_ = CONFIG[kind]
    destination = MODELS / version
    if destination.exists():
        raise FileExistsError(version)
    csv = TRAINING / (csv_name + ".csv")
    generated = pd.DataFrame(synthetic_rows(kind))
    if not csv.exists():
        generated.to_csv(csv, index=False, encoding="utf-8")
    data = pd.read_csv(csv)
    if not data.equals(pd.read_csv(io.StringIO(generated.to_csv(index=False)))) or data.isna().any().any() or data.sample_id.duplicated().any():
        raise ValueError("Invalid synthetic dataset")
    for row in data[list(fields)].to_dict("records"):
        validate_features(kind, row)
    groups = sorted(data.subject_key.unique())
    random.Random(42).shuffle(groups)
    split = [set(groups[:70]), set(groups[70:85]), set(groups[85:])]
    frames = [data[data.subject_key.isin(group)][list(fields)] for group in split]
    assert not (split[0] & split[1] or split[0] & split[2] or split[1] & split[2])
    started = time.perf_counter()
    candidates = {}
    if kind == ABNORMAL:
        pipeline = Pipeline([("preprocessing", "passthrough"), ("model", IsolationForest(n_jobs=1, random_state=42, contamination="auto"))])
        pipeline.fit(frames[0])
    else:
        best = -2
        for count in range(2, 6):
            candidate = Pipeline([("preprocessing", StandardScaler()), ("model", KMeans(n_clusters=count, n_init=10, random_state=42))])
            candidate.fit(frames[0])
            score = evaluate(kind, candidate, frames[1])["silhouette_score"]
            candidates[str(count)] = score
            if score is not None and score > best:
                pipeline, best = candidate, score
        if best == -2:
            raise ValueError("No valid cluster candidate")
    train_seconds = time.perf_counter() - started
    evaluations = {name: evaluate(kind, pipeline, frame) for name, frame in zip(("validation", "test"), frames[1:])}
    destination.mkdir(parents=True)
    model_file = destination / (filename + ".joblib")
    joblib.dump(pipeline, model_file)
    loaded = joblib.load(model_file)
    started = time.perf_counter()
    predicted = loaded.predict(frames[2].iloc[:1])
    prediction_seconds = time.perf_counter() - started
    assert np.array_equal(predicted, pipeline.predict(frames[2].iloc[:1]))
    estimator = pipeline.named_steps["model"]
    metadata = dict(analysis_type=kind, model_version=version, feature_schema_version=SCHEMA_VERSION, dataset_version=DATASET_VERSION,
                    feature_order=list(fields), feature_types=fields, preprocessing="none" if kind == ABNORMAL else "standard_scaler",
                    algorithm=type(estimator).__name__, hyperparameters=estimator.get_params(), educational_model=True,
                    library_versions={"scikit-learn": sklearn.__version__, "pandas": pd.__version__, "numpy": np.__version__, "joblib": joblib.__version__},
                    model_file_sha256=digest(model_file), training_dataset_sha256=digest(csv), evaluation_metrics=evaluations,
                    validation_candidates=candidates, split_rows=[len(f) for f in frames], split_subjects=[len(g) for g in split],
                    training_seconds=train_seconds, predict_seconds=prediction_seconds, model_bytes=model_file.stat().st_size)
    (destination / "metadata.json").write_text(json.dumps(metadata, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(metadata, ensure_ascii=False), flush=True)


def main():
    with socket.socket() as sock:
        if sock.connect_ex(("127.0.0.1", 8000)) == 0:
            raise RuntimeError("Stop FastAPI before training")
    if requests.get("http://127.0.0.1:11434/api/ps", timeout=3).json().get("models"):
        raise RuntimeError("Ollama model is loaded; wait for idle")
    for kind in CONFIG:
        train(kind)


if __name__ == "__main__":
    main()
