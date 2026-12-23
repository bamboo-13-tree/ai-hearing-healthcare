import json
import unittest
import uuid
from unittest.mock import patch
import pandas as pd
from fastapi import HTTPException
from python.ai_agent import routes as ai
from python.machine_learning.supervised import routes as ml
from python.machine_learning.supervised.contracts import TRAINING, MODELS, SCHEMA_VERSION
from python.machine_learning.unsupervised.contracts import CONFIG, PATTERN, ENVIRONMENT, ABNORMAL, validate_features
from python.tests.test_supervised import SAMPLES


class UnsupervisedTests(unittest.TestCase):
    def setUp(self):
        ai._active = None
        ai._states.clear()
        ml._cached = None

    def tearDown(self):
        self.setUp()

    def request(self, kind, values):
        return ml.AnalysisRequest(request_id=str(uuid.uuid4()), expected_model_version=ml.ALL_CONFIG[kind][1],
                                  feature_schema_version=SCHEMA_VERSION, data_source="MEMBER_RECORD", input_data=values)

    def test_all_seven_share_cache_and_actual_prediction(self):
        samples = dict(SAMPLES)
        for kind, config in CONFIG.items():
            samples[kind] = pd.read_csv(TRAINING / (config[0] + ".csv"))[list(config[3])].to_dict("records")[0]
        for kind in [PATTERN, *SAMPLES, ENVIRONMENT, ABNORMAL, PATTERN]:
            result = ml.analyze(kind, self.request(kind, samples[kind]))["result"]
            self.assertEqual(kind, ml._cached[0])
            if kind in (PATTERN, ENVIRONMENT):
                self.assertIn(result["cluster_id"], range(2 if kind == PATTERN else 4))
                self.assertIn("교육용", result["cluster_summary"])
            if kind == ABNORMAL:
                self.assertIs(type(result["is_anomaly"]), bool)
        self.assertIsNone(ai._active)

    def test_csv_metadata_and_evaluation(self):
        for kind, config in CONFIG.items():
            frame = pd.read_csv(TRAINING / (config[0] + ".csv"))
            self.assertEqual(400, len(frame))
            self.assertEqual(100, frame.subject_key.nunique())
            self.assertTrue(frame.data_source.eq("SYNTHETIC").all())
            self.assertFalse(any("label" in name for name in frame.columns))
            for row in frame[list(config[3])].to_dict("records"):
                validate_features(kind, row)
            metadata = json.loads((MODELS / config[1] / "metadata.json").read_text(encoding="utf-8"))
            self.assertEqual([280, 60, 60], metadata["split_rows"])
            self.assertEqual([70, 15, 15], metadata["split_subjects"])
            self.assertEqual(list(config[3]), metadata["feature_order"])
            if kind == ABNORMAL:
                self.assertEqual("auto", metadata["hyperparameters"]["contamination"])
                self.assertEqual(60, sum(metadata["evaluation_metrics"]["test"][k] for k in ("normal_count", "anomaly_count")))
            else:
                self.assertEqual("standard_scaler", metadata["preprocessing"])
                self.assertEqual(max(metadata["validation_candidates"], key=metadata["validation_candidates"].get),
                                 str(metadata["hyperparameters"]["n_clusters"]))

    def test_invalid_and_shared_slot_and_hash(self):
        values = {name: 0 for name in CONFIG[ABNORMAL][3]}
        for bad in [dict(values, night_ratio_delta=.5), dict(values, usage_minutes_delta=True), dict(values, extra=1)]:
            with self.assertRaises(HTTPException) as error:
                ml.analyze(ABNORMAL, self.request(ABNORMAL, bad))
            self.assertEqual(422, error.exception.status_code)
        ai.begin_work(("fixture", "action"), 429, "AI_BUSY")
        with self.assertRaises(HTTPException) as error:
            ml.analyze(ABNORMAL, self.request(ABNORMAL, values))
        self.assertEqual("ML_BUSY", error.exception.detail)
        ai.finish_work(("fixture", "action"), True)
        with patch.object(ml, "digest", return_value="mismatch"):
            with self.assertRaises(HTTPException) as error:
                ml.analyze(ABNORMAL, self.request(ABNORMAL, values))
            self.assertEqual("MODEL_NOT_READY", error.exception.detail)
        self.assertIsNone(ml._cached)
