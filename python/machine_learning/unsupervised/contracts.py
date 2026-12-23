"""Approved 16 unsupervised features, without label columns."""
import math
from python.machine_learning.supervised.contracts import FeatureError

PATTERN = "HEARING_CHANGE_PATTERN"
ENVIRONMENT = "USER_ENVIRONMENT_ANALYSIS"
ABNORMAL = "ABNORMAL_USAGE_PATTERN"
ENV_NAMES = ("quiet", "conversation", "noisy", "other")
TIME_NAMES = ("morning", "afternoon", "evening", "night")
CONFIG = {
    PATTERN: ("hearing_change_patterns", "hearing-change-patterns-v1.0.0", "hearing_change_patterns",
              {**{f"change_{hz}_db": "float64" for hz in (500, 1000, 2000, 4000)}, "elapsed_days": "int32"}, None, (), ()),
    ENVIRONMENT: ("user_environment_patterns", "user-environment-v1.0.0", "environment_patterns",
                  {"avg_daily_usage_minutes": "float64", **{f"{name}_usage_ratio": "float64" for name in ENV_NAMES}}, None, (), ()),
    ABNORMAL: ("abnormal_usage_patterns", "abnormal-usage-v1.0.0", "abnormal_usage",
               {"usage_minutes_delta": "float64", "session_count_delta": "float64",
                **{f"{name}_ratio_delta": "float64" for name in TIME_NAMES}}, None, (), ()),
}


def validate_features(kind, values):
    fields = CONFIG[kind][3]
    if not isinstance(values, dict) or set(values) != set(fields):
        raise FeatureError("INVALID_FEATURE")
    for name, datatype in fields.items():
        value = values[name]
        if type(value) not in (int, float) or not math.isfinite(value):
            raise FeatureError("INVALID_FEATURE")
        if datatype == "int32" and type(value) is not int:
            raise FeatureError("INVALID_FEATURE")
        if name == "elapsed_days":
            bounds = (30, 180)
        elif name.startswith("change_"):
            bounds = (-130, 130)
        elif name == "avg_daily_usage_minutes":
            bounds = (0, 1440)
        elif name == "usage_minutes_delta":
            bounds = (-1440, 1440)
        elif name == "session_count_delta":
            continue
        else:
            bounds = (0, 1) if kind == ENVIRONMENT else (-1, 1)
        if not bounds[0] <= value <= bounds[1]:
            raise FeatureError("INVALID_FEATURE")
    if kind == ENVIRONMENT and not math.isclose(sum(values[f"{n}_usage_ratio"] for n in ENV_NAMES), 1, abs_tol=1e-8):
        raise FeatureError("INVALID_FEATURE")
    if kind == ABNORMAL and not math.isclose(sum(values[f"{n}_ratio_delta"] for n in TIME_NAMES), 0, abs_tol=1e-8):
        raise FeatureError("INVALID_FEATURE")
    return {name: values[name] for name in fields}


def cluster_summary(kind, cluster, model):
    centers = model.named_steps["preprocessing"].inverse_transform(model.named_steps["model"].cluster_centers_)
    center = centers[cluster]
    if kind == PATTERN:
        changes = ", ".join(f"{hz}Hz {value:+.1f}dB" for hz, value in zip((500, 1000, 2000, 4000), center[:4]))
        return f"교육용 군집 {cluster}: 중심 변화량 {changes}, 검사 간격 {center[4]:.1f}일"
    ratios = ", ".join(f"{name} {value:.1%}" for name, value in zip(("조용함", "대화", "소음", "기타"), center[1:]))
    return f"교육용 군집 {cluster}: 중심 일평균 {center[0]:.1f}분, {ratios}"
