# JunyoungJung · 2026-12-17
import json
from pathlib import Path
import sys
from tempfile import TemporaryDirectory
import unittest

from fastapi.testclient import TestClient

sys.path.insert(0, str(Path(__file__).parent / "practice/v4-streaming"))
from v4_stream import create_app


class GapTest(unittest.TestCase):
    def test_late_delta_before_current_done(self):
        with TemporaryDirectory() as directory, TestClient(
            create_app(Path(directory) / "v4.db", delay=0)
        ) as client:
            for number, question in [(17, "방금 그 과정을 교재와 함께 설명해 줘."), (18, "안녕")]:
                body = {"attempt_id": number, "question": question}
                client.post("/turns", json=body).raise_for_status()
            client.post("/turns/17/cancel?seq=3").raise_for_status()
            self.assertEqual(410, client.get("/turns/17/events").status_code)

            def events(query):
                response = client.get("/turns/18/events" + query).raise_for_status()
                return [json.loads(line) for line in response.iter_lines()]

            normal = events("")
            delayed = events("?late_from=17")
            self.assertEqual([1, 2, 3, 4], [event["seq"] for event in normal])
            self.assertEqual({"turn": 17, "seq": 4, "type": "delta", "text": "보면 뿌리는 물"}, delayed[3])
            self.assertEqual(normal, delayed[:3] + delayed[4:])
            self.assertEqual([normal[-1]], events("?after=3&late_from=17"))
            self.assertEqual(409, client.get("/turns/18/events?late_from=18").status_code)

    def test_same_turn_after_gap(self):
        with TemporaryDirectory() as directory, TestClient(
            create_app(Path(directory) / "v4.db", delay=0)
        ) as client:
            body = {"attempt_id": 17, "question": "방금 그 과정을 교재와 함께 설명해 줘."}
            turn = client.post("/turns", json=body).raise_for_status().json()

            def receive(after):
                response = client.get(f"/turns/17/events?after={after}&gap=true")
                return [json.loads(line) for line in response.raise_for_status().iter_lines()]

            first = receive(0)
            self.assertEqual([1, 2, 2, 4], [event["seq"] for event in first])
            rest = receive(2)
            self.assertEqual(list(range(3, 14)), [event["seq"] for event in rest])
            self.assertTrue(all(event["turn"] == 17 for event in first + rest))
            receipt = client.post("/turns/17/complete?seq=13").raise_for_status().json()
            self.assertEqual(turn["answer"], receipt["text"])


if __name__ == "__main__":
    unittest.main()
