# JunyoungJung · 2026-12-17
"""TutorAtlas V4 가상 서버. 실제 학습자 정보 없이 로컬에서 실행한다."""
from pathlib import Path
import sys

import uvicorn

sys.path.insert(0, str(Path(__file__).parent / "practice/v4-streaming"))
from v4_stream import create_app

if __name__ == "__main__":
    uvicorn.run(create_app(delay=0.7), host="127.0.0.1", port=18042)
