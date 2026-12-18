"""정준영 · 2026-12-18 · 로컬에서 완성 교재만 제공한다."""
from functools import partial
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
import re
import sys


class BookServer(ThreadingHTTPServer):
    # 리더가 시작하면서 JS, 스타일, 사진을 동시에 요청한다.
    request_queue_size = 64


class BookHandler(SimpleHTTPRequestHandler):
    """동영상 플레이어의 단일 바이트 범위 요청을 처리한다."""

    def send_head(self):
        self.remaining = None
        path = Path(self.translate_path(self.path))
        if path.suffix != ".mp4" or not path.is_file():
            return super().send_head()
        size = path.stat().st_size
        match = re.fullmatch(r"bytes=([0-9]{0,19})-([0-9]{0,19})", self.headers.get("Range", ""))
        if not match or not any(match.groups()) or "If-Range" in self.headers:
            return super().send_head()
        left, right = match.groups()
        start = int(left) if left else max(0, size - int(right))
        end = min(size - 1, int(right)) if left and right else size - 1
        if start > end:
            self.send_response(416)
            self.send_header("Content-Range", f"bytes */{size}")
            self.send_header("Content-Length", "0")
            self.end_headers()
            return None
        self.remaining = end - start + 1
        self.send_response(206)
        self.send_header("Content-Type", "video/mp4")
        self.send_header("Content-Range", f"bytes {start}-{end}/{size}")
        self.send_header("Content-Length", str(self.remaining))
        self.end_headers()
        source = path.open("rb")
        source.seek(start)
        return source

    def end_headers(self):
        if self.path.split("?")[0].endswith(".mp4"):
            self.send_header("Accept-Ranges", "bytes")
        super().end_headers()

    def copyfile(self, source, outputfile):
        if self.remaining is None:
            return super().copyfile(source, outputfile)
        try:
            while self.remaining:
                data = source.read(min(self.remaining, 64 * 1024))
                if not data:
                    break
                outputfile.write(data)
                self.remaining -= len(data)
        except (BrokenPipeError, ConnectionResetError):
            # 장면을 바꾸면 브라우저가 이전 요청을 취소한다.
            return


if __name__ == "__main__":
    site = Path(sys.argv[1]).resolve(strict=True)
    if not (site / "book-data.js").is_file():
        raise SystemExit("교재 빌드 경로를 확인하세요.")
    handler = partial(BookHandler, directory=str(site))
    with BookServer(("127.0.0.1", 8786), handler) as server:
        server.serve_forever()
