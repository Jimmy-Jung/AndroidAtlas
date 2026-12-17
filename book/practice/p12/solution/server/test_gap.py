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
