"""JunyoungJung · 2026-12-17 · 로컬에서 완성 교재만 제공한다."""
from functools import partial
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
import sys


class BookServer(ThreadingHTTPServer):
    # 리더가 시작하면서 JS, 스타일, 사진을 동시에 요청한다.
    request_queue_size = 64


if __name__ == "__main__":
    site = Path(sys.argv[1]).resolve(strict=True)
    if not (site / "book-data.js").is_file():
        raise SystemExit("교재 빌드 경로를 확인하세요.")
    handler = partial(SimpleHTTPRequestHandler, directory=str(site))
    with BookServer(("127.0.0.1", 8786), handler) as server:
        server.serve_forever()
