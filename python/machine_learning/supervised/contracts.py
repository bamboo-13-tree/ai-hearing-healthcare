"""Approved supervised feature and output contracts."""
from pathlib import Path
import math

ROOT = Path(__file__).resolve().parents[3]
TRAINING = ROOT / "data" / "training"
MODELS = ROOT / "data" / "models"
SCHEMA_VERSION = "2.0.0"
DATASET_VERSION = "20261223.001"
NOISE = "NOISE_ENVIRONMENT_CLASSIFICATION"
CHANGE = "HEARING_CHANGE_PREDICTION"
SETTING = "HEARING_AID_SETTING_RECOMMENDATION"
FAULT = "HEARING_AID_ANOMALY_DETECTION"
ENVIRONMENTS = ("QUIET", "CONVERSATION", "NOISY", "OTHER")
PROFILES = {"PROFILE_01": ("BASIC", 2, 0), "PROFILE_02": ("CONVERSATION", 2, 1),
            "PROFILE_03": ("NOISE_REDUCTION", 2, 2), "PROFILE_04": ("LOW_VOLUME", 1, 1)}
PRODUCTS = ("DEMO_A", "DEMO_B")
EAR = ("LEFT", "RIGHT")
FREQUENCIES = (500, 1000, 2000, 4000)
DEVICE = ("NORMAL", "ABNORMAL", "UNKNOWN")
CONFIG = {
    NOISE: ("noise_environment", "noise-environment-v1.0.0", "noise_environment",
            {"noise_level_db": "float64"}, "environment_label", (), ENVIRONMENTS),
    CHANGE: ("hearing_change_prediction", "hearing-change-v1.0.0", "hearing_change_prediction",
             {"ear_side": "string", "frequency_hz": "int32", "previous_threshold_db": "float64",
              "current_threshold_db": "float64", "elapsed_days": "int32"}, "future_change_db",
             ("ear_side", "frequency_hz"), ()),
    SETTING: ("hearing_aid_setting_recommendation", "setting-recommendation-v1.0.0", "setting_recommendation",
              {"product_code": "string", "ear_side": "string", "threshold_500_db": "float64",
               "threshold_1000_db": "float64", "threshold_2000_db": "float64", "threshold_4000_db": "float64",
               "environment_code": "string", "current_volume_level": "int32",
               "current_noise_reduction_level": "int32"}, "verified_profile_code",
              ("product_code", "ear_side", "environment_code"), tuple(PROFILES)),
    FAULT: ("hearing_aid_fault_detection", "fault-detection-v1.0.0", "fault_detection",
            {"product_code": "string", "battery_level": "float64", "device_status": "string", "error_count": "int32"},
            "verified_fault_status", ("product_code", "device_status"), ("NORMAL", "FAULT")),
}
CATEGORIES = {"product_code": PRODUCTS, "ear_side": EAR, "frequency_hz": FREQUENCIES,
              "environment_code": ENVIRONMENTS, "device_status": DEVICE}
RANGES = {"noise_level_db": (0, 140), "previous_threshold_db": (-10, 120),
          "current_threshold_db": (-10, 120), "elapsed_days": (30, 180),
          **{f"threshold_{hz}_db": (-10, 120) for hz in FREQUENCIES},
          "current_volume_level": (0, 4), "current_noise_reduction_level": (0, 2),
          "battery_level": (0, 100), "error_count": (0, 2147483647)}


class FeatureError(ValueError):
    pass


def validate_features(analysis_type, values):
    fields = CONFIG[analysis_type][3]
    if not isinstance(values, dict) or set(values) != set(fields):
        raise FeatureError("INVALID_FEATURE")
    validated = {}
    for name, kind in fields.items():
        value = values[name]
        if kind == "string":
            if not isinstance(value, str) or not value:
                raise FeatureError("INVALID_FEATURE")
        elif kind == "int32":
            if type(value) is not int:
                raise FeatureError("INVALID_FEATURE")
        elif type(value) not in (int, float) or not math.isfinite(value):
            raise FeatureError("INVALID_FEATURE")
        if name in CATEGORIES and value not in CATEGORIES[name]:
            raise FeatureError("UNSUPPORTED_CATEGORY")
        if name in RANGES and not RANGES[name][0] <= value <= RANGES[name][1]:
            raise FeatureError("INVALID_FEATURE")
        validated[name] = value
    return validated
