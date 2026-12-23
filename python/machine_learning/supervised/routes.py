"""Internal inference. All seven models share one cache and the AI execution slot."""
import hashlib
import json
import math
import time
from fastapi import APIRouter, HTTPException
from pydantic import BaseModel, ConfigDict, Field
from python.ai_agent.routes import begin_work, finish_work, status
from .contracts import (CONFIG, MODELS, TRAINING, SCHEMA_VERSION, DATASET_VERSION,
                        NOISE, CHANGE, SETTING, FAULT, PROFILES, FeatureError, validate_features)
from python.machine_learning.unsupervised import contracts as unsupervised

ALL_CONFIG = CONFIG | unsupervised.CONFIG

router = APIRouter(prefix="/internal/ml")
_cached = None


class AnalysisRequest(BaseModel):
    model_config = ConfigDict(extra="forbid", strict=True)
    request_id: str = Field(min_length=1, max_length=64)
    expected_model_version: str
    feature_schema_version: str
    data_source: str
    input_data: dict


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def load_model(kind):
    global _cached
    csv_name, version, model_name, fields, label, categories, labels = ALL_CONFIG[kind]
    if _cached is not None and _cached[0] == kind:
        return _cached[1], _cached[2]
    # Release the previous model before loading another one.
    _cached = None
    directory = MODELS / version
    model_path = directory / (model_name + ".joblib")
    metadata_path = directory / "metadata.json"
    if (not model_path.is_file() or not metadata_path.is_file()
            or not model_path.resolve().is_relative_to(MODELS.resolve())
            or not metadata_path.resolve().is_relative_to(MODELS.resolve())):
        raise HTTPException(503, "MODEL_NOT_READY")
    try:
        import joblib
        import numpy
        import pandas
        import sklearn
        metadata = json.loads(metadata_path.read_text(encoding="utf-8"))
        if (metadata["model_version"] != version or metadata["analysis_type"] != kind
                or metadata["feature_schema_version"] != SCHEMA_VERSION or metadata["dataset_version"] != DATASET_VERSION):
            raise HTTPException(503, "MODEL_VERSION_MISMATCH")
        if (metadata["feature_order"] != list(fields) or metadata["feature_types"] != fields
                or metadata["educational_model"] is not True
                or metadata["library_versions"] != {"scikit-learn": sklearn.__version__, "pandas": pandas.__version__,
                                                   "numpy": numpy.__version__, "joblib": joblib.__version__}
                or metadata["model_file_sha256"] != digest(model_path)
                or metadata["training_dataset_sha256"] != digest(TRAINING / (csv_name + ".csv"))):
            raise HTTPException(503, "MODEL_NOT_READY")
        if kind == SETTING and metadata["profile_mapping"] != {
            key: {"program_name": value[0], "volume_level": value[1], "noise_reduction_level": value[2]}
            for key, value in PROFILES.items()
        }:
            raise HTTPException(503, "MODEL_NOT_READY")
        model = joblib.load(model_path)
        feature_names = (model.named_steps["model"].feature_names_in_ if not categories and (kind in CONFIG or kind == unsupervised.ABNORMAL)
                         else model.feature_names_in_)
        if list(feature_names) != list(fields):
            raise HTTPException(503, "MODEL_NOT_READY")
        _cached = (kind, model, metadata)
        return model, metadata
    except HTTPException:
        raise
    except Exception:
        raise HTTPException(503, "MODEL_NOT_READY") from None


def predict(kind, values, model):
    import pandas as pd
    frame = pd.DataFrame([values], columns=list(ALL_CONFIG[kind][3]))
    prediction = model.predict(frame)[0]
    if kind == unsupervised.ABNORMAL:
        return {"is_anomaly": bool(prediction == -1)}
    if kind in (unsupervised.PATTERN, unsupervised.ENVIRONMENT):
        cluster = int(prediction)
        return {"cluster_id": cluster, "cluster_summary": unsupervised.cluster_summary(kind, cluster, model)}
    if kind == CHANGE:
        change = float(prediction)
        threshold = change + values["current_threshold_db"]
        if not math.isfinite(change) or not -10 <= threshold <= 120:
            raise HTTPException(422, "PREDICTION_OUT_OF_RANGE")
        return {"predicted_change_db": change, "predicted_threshold_db": threshold, "prediction_horizon_days": 90}
    classes = list(model.classes_)
    probabilities = model.predict_proba(frame)[0]
    score = float(probabilities[classes.index(prediction)])
    if not math.isfinite(score) or not 0 <= score <= 1:
        raise HTTPException(422, "PREDICTION_OUT_OF_RANGE")
    if kind == NOISE:
        return {"environment_code": str(prediction), "model_score": score}
    if kind == SETTING:
        program, volume, noise = PROFILES[str(prediction)]
        return {"recommended_profile_code": str(prediction), "program_name": program,
                "volume_level": volume, "noise_reduction_level": noise, "model_score": score}
    fault_score = float(probabilities[classes.index("FAULT")])
    if not math.isfinite(fault_score) or not 0 <= fault_score <= 1:
        raise HTTPException(422, "PREDICTION_OUT_OF_RANGE")
    return {"predicted_fault_status": str(prediction), "fault_score": fault_score}


@router.post("/{analysis_type}")
def analyze(analysis_type: str, request: AnalysisRequest):
    if analysis_type not in ALL_CONFIG:
        raise HTTPException(503, "MODEL_NOT_READY")
    key = (request.request_id, "ml:" + analysis_type)
    begin_work(key, 503, "ML_BUSY")
    started = time.monotonic()
    try:
        if (request.expected_model_version != ALL_CONFIG[analysis_type][1]
                or request.feature_schema_version != SCHEMA_VERSION):
            raise HTTPException(503, "MODEL_VERSION_MISMATCH")
        if request.data_source not in ("SYNTHETIC", "MEMBER_RECORD"):
            raise HTTPException(422, "INVALID_FEATURE")
        try:
            validator = unsupervised.validate_features if analysis_type in unsupervised.CONFIG else validate_features
            values = validator(analysis_type, request.input_data)
        except FeatureError as error:
            raise HTTPException(422, str(error)) from None
        model, metadata = load_model(analysis_type)
        try:
            result = predict(analysis_type, values, model)
        except HTTPException:
            raise
        except Exception:
            raise HTTPException(502, "INVALID_ML_RESPONSE") from None
        if time.monotonic() - started > 120:
            raise HTTPException(504, "ML_TIMEOUT")
        return {"request_id": request.request_id, "analysis_type": analysis_type,
                "model_version": metadata["model_version"], "feature_schema_version": SCHEMA_VERSION,
                "dataset_version": metadata["dataset_version"], "educational_model": True, "result": result}
    finally:
        finish_work(key, True)


@router.get("/status/{request_id}/{analysis_type}")
def ml_status(request_id: str, analysis_type: str):
    return status(request_id, "ml:" + analysis_type)
