"""Generate reproducible educational CSVs and train four models sequentially.
No service records are read. Run offline from the repository root.
"""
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
from sklearn.compose import ColumnTransformer
from sklearn.ensemble import RandomForestClassifier
from sklearn.linear_model import LinearRegression
from sklearn.metrics import (accuracy_score, f1_score, precision_score, recall_score,
                             confusion_matrix, mean_absolute_error, root_mean_squared_error)
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import OneHotEncoder
from .contracts import *


def sha256(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def synthetic_rows(kind):
    rng = random.Random(42)
    for subject in range(100):
        for index in range(4):
            current = date(2026, 8, 1) + timedelta(days=index)
            row = {"sample_id": f"sample-{subject:03}-{index}", "subject_key": f"synthetic-{subject:03}",
                   "device_key": f"synthetic-device-{subject:03}", "observed_at": f"{current}T12:00:00+09:00",
                   "data_source": "SYNTHETIC", "dataset_version": DATASET_VERSION,
                   "label_source": "SYNTHETIC", "label_verified_at": f"{current}T12:00:00+09:00"}
            if kind == NOISE:
                label = ENVIRONMENTS[index]
                row.update(noise_level_db=round(max(0, min(140, rng.gauss([28, 57, 83, 105][index], 12))), 2),
                           duration_seconds=60, environment_label=label)
            elif kind == CHANGE:
                elapsed = rng.randint(30, 180)
                future_elapsed = rng.randint(75, 105)
                previous = rng.randint(5, 70)
                threshold = previous + rng.randint(-8, 12)
                future = round(threshold + (threshold - previous) * future_elapsed / elapsed + rng.gauss(0, 3), 2)
                row.update(ear_side=EAR[index % 2], frequency_hz=FREQUENCIES[index],
                           previous_threshold_db=previous, current_threshold_db=threshold, elapsed_days=elapsed,
                           previous_test_date=str(current - timedelta(days=elapsed)), current_test_date=str(current),
                           future_test_date=str(current + timedelta(days=future_elapsed)),
                           future_elapsed_days=future_elapsed, future_threshold_db=future,
                           future_change_db=round((future - threshold) * 90 / future_elapsed, 8),
                           label_verified_at=f"{current + timedelta(days=future_elapsed)}T12:00:00+09:00")
            elif kind == SETTING:
                thresholds = [rng.randint(10, 75) for _ in FREQUENCIES]
                row.update(product_code=PRODUCTS[subject % 2], ear_side=EAR[index % 2],
                           **{f"threshold_{hz}_db": t for hz, t in zip(FREQUENCIES, thresholds)},
                           environment_code=ENVIRONMENTS[index], current_volume_level=rng.randrange(5),
                           current_noise_reduction_level=rng.randrange(3),
                           verified_profile_code=tuple(PROFILES)[index if rng.random() > 0.12 else rng.randrange(4)])
            else:
                fault = index % 2 == 1
                row.update(product_code=PRODUCTS[subject % 2],
                           battery_level=round(max(0, min(100, rng.gauss(35 if fault else 75, 20))), 2),
                           device_status=rng.choice(("ABNORMAL", "UNKNOWN") if fault else ("NORMAL", "UNKNOWN")),
                           error_count=rng.randrange(2, 7) if fault else rng.randrange(3),
                           observation_hours=24, verified_fault_status="FAULT" if fault else "NORMAL")
            yield row


def metrics(kind, actual, predicted):
    if kind == CHANGE:
        return {"mae": float(mean_absolute_error(actual, predicted)),
                "rmse": float(root_mean_squared_error(actual, predicted))}
    if kind == FAULT:
        return {"precision": float(precision_score(actual, predicted, pos_label="FAULT", zero_division=0)),
                "recall": float(recall_score(actual, predicted, pos_label="FAULT", zero_division=0)),
                "f1": float(f1_score(actual, predicted, pos_label="FAULT", zero_division=0)),
                "confusion_matrix": confusion_matrix(actual, predicted, labels=["NORMAL", "FAULT"]).tolist()}
    return {"accuracy": float(accuracy_score(actual, predicted)),
            "macro_f1": float(f1_score(actual, predicted, average="macro"))}


def train(kind):
    csv_name, version, model_name, fields, label, categories, labels = CONFIG[kind]
    destination = MODELS / version
    if destination.exists():
        raise FileExistsError(f"Existing version: {version}")
    csv = TRAINING / (csv_name + ".csv")
    generated = pd.DataFrame(synthetic_rows(kind))
    if csv.exists():
        data = pd.read_csv(csv)
        if not data.equals(pd.read_csv(io.StringIO(generated.to_csv(index=False)))):
            raise ValueError("Existing training CSV differs from approved generator")
    else:
        generated.to_csv(csv, index=False, encoding="utf-8")
        data = pd.read_csv(csv)
    if data.isna().any().any() or data["sample_id"].duplicated().any():
        raise ValueError("Missing or duplicate sample")
    for row in data[list(fields)].to_dict("records"):
        validate_features(kind, row)
    if labels and not set(data[label]).issubset(labels):
        raise ValueError("Invalid label")
    if kind == NOISE and not data.duration_seconds.eq(60).all():
        raise ValueError("Measurement duration")
    if kind == CHANGE:
        expected = (data.future_threshold_db - data.current_threshold_db) * 90 / data.future_elapsed_days
        if not data.future_elapsed_days.between(75, 105).all() or not np.allclose(expected, data[label], atol=1e-7):
            raise ValueError("Invalid predicted change label")
        if not data.future_threshold_db.between(-10, 120).all():
            raise ValueError("Invalid future threshold")
        current = pd.to_datetime(data.current_test_date)
        if not ((current - pd.to_datetime(data.previous_test_date)).dt.days == data.elapsed_days).all():
            raise ValueError("Invalid previous date")
        if not ((pd.to_datetime(data.future_test_date) - current).dt.days == data.future_elapsed_days).all():
            raise ValueError("Invalid future date")
    if kind == FAULT and not data.observation_hours.eq(24).all():
        raise ValueError("Observation hours")
    groups = sorted(data.subject_key.unique())
    random.Random(42).shuffle(groups)
    split = [set(groups[:70]), set(groups[70:85]), set(groups[85:])]
    parts = [data[data.subject_key.isin(group)] for group in split]
    assert not (split[0] & split[1] or split[0] & split[2] or split[1] & split[2])
    preprocessing = ColumnTransformer([("categorical", OneHotEncoder(handle_unknown="error"), list(categories))],
                                      remainder="passthrough") if categories else "passthrough"
    estimator = LinearRegression() if kind == CHANGE else RandomForestClassifier(n_estimators=100, random_state=42, n_jobs=1)
    pipeline = Pipeline([("preprocessing", preprocessing), ("model", estimator)])
    start = time.perf_counter()
    pipeline.fit(parts[0][list(fields)], parts[0][label])
    train_seconds = time.perf_counter() - start
    evaluations = {name: metrics(kind, part[label], pipeline.predict(part[list(fields)]))
                   for name, part in zip(("validation", "test"), parts[1:])}
    destination.mkdir(parents=True)
    model_file = destination / (model_name + ".joblib")
    joblib.dump(pipeline, model_file)
    metadata = {"analysis_type": kind, "model_version": version, "feature_schema_version": SCHEMA_VERSION,
                "dataset_version": DATASET_VERSION, "feature_order": list(fields), "feature_types": fields,
                "preprocessing": "one_hot" if categories else "none", "algorithm": type(estimator).__name__,
                "hyperparameters": estimator.get_params(), "educational_model": True,
                "library_versions": {"scikit-learn": sklearn.__version__, "pandas": pd.__version__,
                                     "numpy": np.__version__, "joblib": joblib.__version__},
                "model_file_sha256": sha256(model_file), "training_dataset_sha256": sha256(csv),
                "evaluation_metrics": evaluations, "label_mapping": list(labels) if labels else {"future_change_db": "90-day dB HL"},
                "split_rows": [len(part) for part in parts], "split_subjects": [len(group) for group in split],
                "training_seconds": train_seconds, "model_bytes": model_file.stat().st_size}
    if kind == SETTING:
        metadata["profile_mapping"] = {key: {"program_name": val[0], "volume_level": val[1],
                                            "noise_reduction_level": val[2]} for key, val in PROFILES.items()}
    (destination / "metadata.json").write_text(json.dumps(metadata, ensure_ascii=False, indent=2), encoding="utf-8")
    loaded = joblib.load(model_file)
    start = time.perf_counter()
    actual = loaded.predict(parts[2][list(fields)].iloc[:1])
    elapsed = time.perf_counter() - start
    assert np.array_equal(actual, pipeline.predict(parts[2][list(fields)].iloc[:1]))
    print(json.dumps({"analysis_type": kind, "version": version, "rows": metadata["split_rows"],
                      "subjects": metadata["split_subjects"], "metrics": evaluations, "train_seconds": train_seconds,
                      "predict_seconds": elapsed, "model_bytes": metadata["model_bytes"]}), flush=True)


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
