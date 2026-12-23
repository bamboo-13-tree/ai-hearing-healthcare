import json
import unittest
from unittest.mock import patch
from uuid import uuid4

import requests
from fastapi import HTTPException
from python.ai_agent import routes


class AgentTests(unittest.TestCase):
    def setUp(self):
        routes._states.clear()
        routes._active = None

    def tearDown(self):
        routes._states.clear()
        routes._active = None

    def test_schema_and_model_options(self):
        self.assertEqual(9, len(routes.ACTION_PARAMETERS))
        with patch.object(routes.requests, "post") as post:
            response = post.return_value
            response.ok = True
            response.json.return_value = {"done": True, "response": '{"actions":[]}'}
            request_id = str(uuid4())
            self.assertEqual([], routes.select_action(routes.ActionRequest(request_id=request_id, question="list"))["actions"])
            options = post.call_args.kwargs["json"]
            self.assertEqual("gemma3:4b", options["model"])
            self.assertEqual({"temperature": 0, "num_ctx": 4096, "num_predict": 256, "num_gpu": 0}, options["options"])
            self.assertEqual((3, 120), post.call_args.kwargs["timeout"])
            self.assertEqual("FINISHED", routes.status(request_id, "action")["state"])

    def test_timeout_retains_slot(self):
        with patch.object(routes.requests, "post", side_effect=requests.ReadTimeout):
            request_id = str(uuid4())
            with self.assertRaises(HTTPException) as error:
                routes.select_action(routes.ActionRequest(request_id=request_id, question="list"))
            self.assertEqual(504, error.exception.status_code)
            self.assertEqual("UNKNOWN", routes.status(request_id, "action")["state"])
            with self.assertRaises(HTTPException) as error:
                routes.select_action(routes.ActionRequest(request_id=str(uuid4()), question="list"))
            self.assertEqual(429, error.exception.status_code)

    def test_selection_schema_defers_required_targets_to_server(self):
        schema = routes.action_schema()
        variants = schema["properties"]["actions"]["items"]["oneOf"]
        parameters = {variant["properties"]["action"]["const"]: variant["properties"]["parameters"]
                      for variant in variants}
        self.assertEqual(9, len(parameters))
        for action in ("GET_HEARING_AID_SETTINGS", "GET_HEARING_AID_USAGE_LOGS", "GET_HEARING_AID_STATUS_LOGS",
                       "GET_HEARING_TEST_RESULTS"):
            schema = parameters[action]
            target = "hearing_test_id" if action == "GET_HEARING_TEST_RESULTS" else "hearing_aid_id"
            self.assertNotIn(target, schema["properties"])
            self.assertNotIn(target, schema["required"])
            self.assertFalse(schema["additionalProperties"])
        self.assertNotIn("hearing_aid_id", parameters["GET_HEARING_AIDS"]["properties"])
        self.assertEqual(1, routes.action_schema()["properties"]["actions"]["maxItems"])
        self.assertNotIn("period_start", parameters["GET_HEARING_AID_USAGE_LOGS"]["properties"])
        dated_variants = routes.action_schema(question="2026-12-01부터 2026-12-02까지")["properties"]["actions"]["items"]["oneOf"]
        dated = next(item["properties"]["parameters"] for item in dated_variants
                     if item["properties"]["action"]["const"] == "GET_HEARING_AID_USAGE_LOGS")
        self.assertIn("period_start", dated["properties"])
        self.assertIn("period_end", dated["properties"])
        for kind, action in (("hearing_aid_id", "GET_HEARING_AID_SETTINGS"),
                             ("hearing_test_id", "GET_HEARING_TEST_RESULTS")):
            explicit_variants = routes.action_schema("101", kind)["properties"]["actions"]["items"]["oneOf"]
            explicit = next(item["properties"]["parameters"] for item in explicit_variants
                            if item["properties"]["action"]["const"] == action)
            self.assertEqual("101", explicit["properties"][kind]["const"])
            self.assertIn(kind, explicit["required"])

    def test_missing_id_selection_and_multiple_action_rejection(self):
        with patch.object(routes.requests, "post") as post:
            post.return_value.ok = True
            action = {"action": "GET_HEARING_AID_SETTINGS", "parameters": {}}
            post.return_value.json.return_value = {"done": True, "response": json.dumps({"actions": [action]})}
            result = routes.select_action(routes.ActionRequest(request_id=str(uuid4()), question="내 보청기 설정"))
            self.assertEqual([action], result["actions"])
            post.return_value.json.return_value = {"done": True, "response": json.dumps({"actions": [action, action]})}
            with self.assertRaises(HTTPException) as error:
                routes.select_action(routes.ActionRequest(request_id=str(uuid4()), question="내 보청기 설정"))
            self.assertEqual(502, error.exception.status_code)

    def test_invalid_model_response_and_context_limit(self):
        with patch.object(routes.requests, "post") as post:
            post.return_value.ok = True
            post.return_value.json.return_value = {"done": True, "response": "invalid"}
            with self.assertRaises(HTTPException) as error:
                routes.select_action(routes.ActionRequest(request_id=str(uuid4()), question="list"))
            self.assertEqual(502, error.exception.status_code)
            self.assertIsNone(routes._active)
            with self.assertRaises(HTTPException) as error:
                routes.answer(routes.AnswerRequest(request_id=str(uuid4()), action="GET_HEARING_AIDS",
                                                 data=[{"text": "a" * 4000}]))
            self.assertEqual(400, error.exception.status_code)
            self.assertEqual(1, post.call_count)

    def test_answer_options_and_response(self):
        with patch.object(routes.requests, "post") as post:
            post.return_value.ok = True
            post.return_value.json.return_value = {"done": True, "response": json.dumps({"answer": "기록입니다."})}
            result = routes.answer(routes.AnswerRequest(request_id=str(uuid4()), action="GET_HEARING_AIDS", data=[{"id": "1"}]))
            self.assertEqual("기록입니다.", result["answer"])
            self.assertEqual(512, post.call_args.kwargs["json"]["options"]["num_predict"])

    def test_confirmed_connection_refusal_releases_slot(self):
        failure = requests.ConnectionError()
        failure.__cause__ = ConnectionRefusedError(10061, "fixture refusal")
        request_id = str(uuid4())
        with patch.object(routes.requests, "post", side_effect=failure):
            with self.assertRaises(HTTPException) as error:
                routes.select_action(routes.ActionRequest(request_id=request_id, question="list"))
            self.assertEqual(503, error.exception.status_code)
            self.assertEqual("FINISHED", routes.status(request_id, "action")["state"])
            self.assertIsNone(routes._active)

    def test_duplicate_json_and_non_korean_answer_rejected(self):
        with patch.object(routes.requests, "post") as post:
            post.return_value.ok = True
            post.return_value.json.return_value = {"done": True, "response": '{"actions":[],"actions":[]}'}
            with self.assertRaises(HTTPException) as error:
                routes.select_action(routes.ActionRequest(request_id=str(uuid4()), question="list"))
            self.assertEqual(502, error.exception.status_code)
            post.return_value.json.return_value = {"done": True, "response": '{"answer":"English only"}'}
            with self.assertRaises(HTTPException) as error:
                routes.answer(routes.AnswerRequest(request_id=str(uuid4()), action="GET_HEARING_AIDS", data=[]))
            self.assertEqual(502, error.exception.status_code)


if __name__ == "__main__":
    unittest.main()
