"""정준영 · 2026-12-18 · 영상 탐색과 일반 파일 응답을 함께 확인한다."""
from functools import partial
from http.client import HTTPConnection
from pathlib import Path
from threading import Thread
import unittest

from android_atlas.serve import BookHandler, BookServer


class VideoRequestTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        folder = Path(__file__).resolve().parents[1] / "media"
        cls.media = (folder / "p13-dialogue.mp4").read_bytes()
        cls.server = BookServer(("127.0.0.1", 0), partial(BookHandler, directory=str(folder)))
        cls.addClassCleanup(cls.server.server_close)
        Thread(target=cls.server.serve_forever, daemon=True).start()
        cls.addClassCleanup(cls.server.shutdown)

    def request(self, region, path="/p13-dialogue.mp4", method="GET"):
        client = HTTPConnection(*self.server.server_address, timeout=5)
        self.addCleanup(client.close)
        client.request(method, path, headers={"Range": "bytes=" + region} if region else {})
        response = client.getresponse()
        return response, response.read()

    def test_video_ranges(self):
        size = len(self.media)
        for region, start, stop in [("0-0", 0, 1), ("1200-1220", 1200, 1221),
                                    ("900-", 900, size), ("-8", size - 8, size),
                                    (f"{size - 2}-{size}", size - 2, size)]:
            with self.subTest(region=region):
                response, body = self.request(region)
                self.assertEqual(response.status, 206)
                self.assertEqual(response.headers["Accept-Ranges"], "bytes")
                self.assertEqual(response.headers["Content-Range"], f"bytes {start}-{stop-1}/{size}")
                self.assertEqual(body, self.media[start:stop])

    def test_invalid_range_and_fallback(self):
        for region in ["9-1", "-0", f"{len(self.media)}-"]:
            response, body = self.request(region)
            self.assertEqual(response.status, 416)
            self.assertEqual(response.headers["Content-Range"], f"bytes */{len(self.media)}")
            self.assertEqual(body, b"")
        response, body = self.request(None, method="HEAD")
        self.assertEqual(response.status, 200)
        self.assertEqual(response.headers["Accept-Ranges"], "bytes")
        self.assertEqual(body, b"")
        response, body = self.request("1-10", "/p13-dialogue.vtt")
        self.assertEqual(response.status, 200)
        self.assertTrue(body.startswith(b"WEBVTT"))
