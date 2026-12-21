"""JunyoungJung · 2026-12-17 · 출판된 전체 영상의 시간표를 녹화본과 대조한다."""
import json
from pathlib import Path
import unittest

from android_atlas.publisher import build_site


class PlaybackTest(unittest.TestCase):
    def test_step_times_count_every_clip_and_reset_at_project_boundaries(self):
        site = build_site(Path(__file__).resolve().parents[1])
        data = site["reader-extension.js"].decode().splitlines()[0]
        lessons = json.loads(data.removeprefix("const lessons = "))
        # P00 2단계에는 템플릿과 기기 선택 장면이 함께 들어간다.
        self.assertEqual(lessons["p00-2"]["start"], 9)
        self.assertEqual(lessons["p00-3"]["start"], 36)
        # ffmpeg로 확인한 녹화 길이. 매번 정수로 반올림하면 P03 4단계가 25초가 된다.
        self.assertAlmostEqual(lessons["p03-4"]["start"], 24.792, places=2)
        self.assertAlmostEqual(lessons["p03-4"]["end"], 68.642, places=2)
        self.assertEqual(lessons["p04-1"]["start"], 0)
