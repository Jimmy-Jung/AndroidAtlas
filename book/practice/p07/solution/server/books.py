# JunyoungJung · 2026-12-17
import json
from collections import Counter
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from threading import Lock
from time import sleep
from urllib.parse import parse_qs, urlsplit


def create_server(port=18075):
    queries = json.loads(Path(__file__).with_name("responses.json").read_text(encoding="utf-8"))["queries"]
    counts = Counter()
    lock = Lock()

    class Books(BaseHTTPRequestHandler):
        def do_GET(self):
            url = urlsplit(self.path)
            params = parse_qs(url.query)
            if url.path != "/books" or "q" not in params or not params.get("id", [""])[0].isdecimal():
                self.send_error(400)
                return
            query = params["q"][0]
            with lock:
                index = counts[query]
                counts[query] += 1
                choices = queries.get(query, queries["empty"])
                step = choices[min(index, len(choices) - 1)]
                label = f'#{params["id"][0]} {query!r} ({index + 1})'
                print(f'요청 {label} {step["ms"]}ms', flush=True)
            sleep(step["ms"] / 1000)
            if step.get("drop"):
                print(f"연결 종료 {label} 응답 없음", flush=True)
                return
            data = json.dumps(step["body"], ensure_ascii=False).encode()
            status = step.get("status", 200)
            self.send_response(status)
            self.send_header("Connection", "close")
            self.send_header("Content-Type", "application/json; charset=utf-8")
            self.send_header("Content-Length", str(len(data)))
            self.end_headers()
            self.wfile.write(data)
            print(f'응답 {label} {status} {data.decode()}', flush=True)

        def log_message(self, *args):
            pass  # 요청과 응답을 위에서 한 줄씩 기록한다.

    return ThreadingHTTPServer(("127.0.0.1", port), Books)


if __name__ == "__main__":
    with create_server() as server:
        print("도서 서버 http://127.0.0.1:18075", flush=True)
        try:
            server.serve_forever()
        except KeyboardInterrupt:
            print("서버 종료")
