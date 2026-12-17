# JunyoungJung · 2026-12-17
"""로컬 영상 두 편만 응답한다. 매 요청의 첫 바이트를 지정한 초만큼 늦춘다."""
import argparse
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from time import sleep

assets = Path(__file__).parent / "app/src/main/assets"


class Video(BaseHTTPRequestHandler):
    def do_GET(self):
        if self.path not in ("/a.mp4", "/b.mp4"):
            self.send_error(404)
            return
        data = (assets / self.path[1:]).read_bytes()
        self.send_response(200)
        self.send_header("Content-Type", "video/mp4")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        sleep(args.seconds)
        try:
            self.wfile.write(data)
        except (BrokenPipeError, ConnectionResetError):
            pass  # 로컬 영상으로 돌아가면 재생기가 요청을 취소할 수 있다.


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--seconds", type=int, default=5, choices=range(7))
    args = parser.parse_args()
    with ThreadingHTTPServer(("127.0.0.1", 18116), Video) as server:
        try:
            server.serve_forever()
        except KeyboardInterrupt:
            pass
