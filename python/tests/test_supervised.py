import unittest
import uuid
import json
from unittest.mock import patch
from fastapi import HTTPException
from python.ai_agent import routes as ai
from python.machine_learning.supervised import routes as ml
from python.machine_learning.supervised.contracts import *


SAMPLES = {
    NOISE: {"noise_level_db": 62.4},
    CHANGE: {"ear_side": "LEFT", "frequency_hz": 1000, "previous_threshold_db": 30,
             "current_threshold_db": 35, "elapsed_days": 90},
    SETTING: {"product_code": "DEMO_A", "ear_side": "LEFT", "threshold_500_db": 30,
              "threshold_1000_db": 35, "threshold_2000_db": 40, "threshold_4000_db": 45,
              "environment_code": "QUIET", "current_volume_level": 2, "current_noise_reduction_level": 1},
    FAULT: {"product_code": "DEMO_A", "battery_level": 45, "device_status": "ABNORMAL", "error_count": 3},
}


def request(kind, **changes):
    args = {"request_id": str(uuid.uuid4()), "expected_model_version": CONFIG[kind][1],
            "feature_schema_version": SCHEMA_VERSION, "data_source": "SYNTHETIC", "input_data": SAMPLES[kind]}
    args.update(changes)
    return ml.AnalysisRequest(**args)


class SupervisedTests(unittest.TestCase):
    def setUp(self):
        ai._active = None
        ai._states.clear()
        ml._cached = None

    def tearDown(self):
        ai._active = None
        ai._states.clear()
        ml._cached = None

    def test_all_models_reload_predict_and_cache_only_one(self):
        for kind in CONFIG:
            req = request(kind)
            output = ml.analyze(kind, req)
            self.assertTrue(output["educational_model"])
            self.assertEqual(req.request_id, output["request_id"])
            self.assertEqual(CONFIG[kind][1], output["model_version"])
            self.assertEqual("FINISHED", ml.ml_status(req.request_id, kind)["state"])
            self.assertEqual(kind, ml._cached[0])
            cached = ml._cached[1]
            ml.analyze(kind, request(kind))
            self.assertIs(cached, ml._cached[1])
            if kind == SETTING:
                self.assertIn(output["result"]["recommended_profile_code"], PROFILES)
            if kind == CHANGE:
                self.assertAlmostEqual(output["result"]["predicted_threshold_db"],
                                       35 + output["result"]["predicted_change_db"])

    def test_csv_group_and_schema_contract(self):
        import pandas as pd
        for kind, config in CONFIG.items():
            frame = pd.read_csv(TRAINING / (config[0] + ".csv"))
            self.assertEqual(400, len(frame))
            self.assertEqual(100, frame.subject_key.nunique())
            self.assertTrue(frame.data_source.eq("SYNTHETIC").all())
            self.assertTrue(frame.label_source.eq("SYNTHETIC").all())
            metadata = json.loads((MODELS / config[1] / "metadata.json").read_text())
            self.assertEqual([70, 15, 15], metadata["split_subjects"])
            self.assertEqual([280, 60, 60], metadata["split_rows"])
            self.assertEqual(list(config[3]), metadata["feature_order"])

    def test_input_version_category_and_range_errors(self):
        for kind, args, code, status in [
            (NOISE, {"input_data": {"noise_level_db": True}}, "INVALID_FEATURE", 422),
            (NOISE, {"input_data": {"noise_level_db": 141}}, "INVALID_FEATURE", 422),
            (CHANGE, {"input_data": {**SAMPLES[CHANGE], "elapsed_days": 29}}, "INVALID_FEATURE", 422),
            (SETTING, {"input_data": {**SAMPLES[SETTING], "product_code": "UNKNOWN"}}, "UNSUPPORTED_CATEGORY", 422),
            (SETTING, {"input_data": {**SAMPLES[SETTING], "current_volume_level": 20}}, "INVALID_FEATURE", 422),
            (FAULT, {"input_data": {**SAMPLES[FAULT], "error_count": 1.5}}, "INVALID_FEATURE", 422),
            (FAULT, {"expected_model_version": "other"}, "MODEL_VERSION_MISMATCH", 503),
        ]:
            with self.assertRaises(HTTPException) as error:
                ml.analyze(kind, request(kind, **args))
            self.assertEqual(code, error.exception.detail)
            self.assertEqual(status, error.exception.status_code)
            self.assertIsNone(ai._active)

    def test_shared_slot_and_hash_rejection(self):
        ai.begin_work(("fixture-ai", "action"), 429, "AI_BUSY")
        with self.assertRaises(HTTPException) as error:
            ml.analyze(NOISE, request(NOISE))
        self.assertEqual("ML_BUSY", error.exception.detail)
        ai.finish_work(("fixture-ai", "action"), True)
        with patch.object(ml, "digest", return_value="mismatch"):
            with self.assertRaises(HTTPException) as error:
                ml.analyze(NOISE, request(NOISE))
            self.assertEqual("MODEL_NOT_READY", error.exception.detail)
            self.assertIsNone(ml._cached)
        ai.begin_work(("fixture-ml", "ml:" + NOISE), 503, "ML_BUSY")
        with self.assertRaises(HTTPException) as error:
            ai.begin_work(("another", "action"), 429, "AI_BUSY")
        self.assertEqual(429, error.exception.status_code)
        ai.finish_work(("fixture-ml", "ml:" + NOISE), True)
