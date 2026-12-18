#!/bin/zsh
# JunyoungJung · 2026-12-17
set -eu
cd "${0:A:h}"
export PATH="/opt/homebrew/bin:$HOME/.local/bin:$PATH"

base=/Volumes/990EVO-1TB
diskutil info -plist "$base" | python3 -B -c 'import sys,plistlib; p=plistlib.loads(sys.stdin.buffer.read());assert (p["MountPoint"],p["VolumeUUID"])==("/Volumes/990EVO-1TB","85D9ECCC-1754-48CD-856D-C41DC3D56220") and p["Internal"] is False and p["WritableVolume"] is True' || {
  print -u2 '지정된 외장 SSD의 마운트 정보나 쓰기 권한을 확인할 수 없습니다.'
  exit 1
}
root="$(pwd -P)"
key="${root##*/}-$(printf %s "$root" | shasum -a 256 | cut -c1-12)"
export agent_build_dir="$base/Developer/AgentBuilds/$key"
python3 -B -c 'import os,pathlib; b=pathlib.Path(os.environ["agent_build_dir"]); assert all(str(p.resolve())==str(p) and not p.is_symlink() for p in [b,b/"tmp"]);(b/"tmp").mkdir(parents=True, exist_ok=True);assert os.stat(b/"tmp").st_dev==os.stat("/Volumes/990EVO-1TB").st_dev'
export TMPDIR="$agent_build_dir/tmp/"
export PYTHONDONTWRITEBYTECODE=1

export UV_CACHE_DIR="$agent_build_dir/uv-cache" UV_PROJECT_ENVIRONMENT="$agent_build_dir/venv" UV_LINK_MODE=copy

python3 -B - <<'PY'
import os, pathlib, hashlib
wheel = pathlib.Path("vendor/atlas_book_engine-0.5.1-py3-none-any.whl")
if hashlib.sha256(wheel.read_bytes()).hexdigest() != "0f834268bee06bc2160d47c479e66aba2eb854534ff3a279d300cfdfcf9cfdda":
    raise SystemExit("Atlas 패키지의 해시가 다릅니다.")
base = pathlib.Path(os.environ["agent_build_dir"])
for name in ("uv-cache", "venv", "site", "atlas.log", "http.log"):
    if (base/name).resolve() != base/name:
        raise SystemExit(f"외장 작업 경로를 확인하세요. {name}")
PY
log="$agent_build_dir/atlas.log"
if ! uv run --locked atlas build . -o "$agent_build_dir/site" >"$log" 2>&1; then
  tail -20 "$log" >&2
  exit 1
fi
[[ "${1:-}" == "--build-only" ]] && exit 0
url='http://127.0.0.1:8786/#book/intro'
if ! curl --fail --silent --location --max-time 2 "http://127.0.0.1:8786/book-data.js" | grep -q '"id": "android-atlas"'; then
  python3 -B android_atlas/serve.py "$agent_build_dir/site" >"$agent_build_dir/http.log" 2>&1 &
  server=$!
  trap 'kill "$server" 2>/dev/null || true' EXIT
  for attempt in {1..30}; do
    kill -0 "$server" 2>/dev/null || { print -u2 '로컬 서버를 시작하지 못했습니다. 8786 포트를 확인하세요.'; exit 1; }
    if curl --fail --silent --location --max-time 2 "http://127.0.0.1:8786/book-data.js" | grep -q '"id": "android-atlas"'; then ready=yes; break; fi
    sleep 0.2
  done
  [[ "${ready:-}" == yes ]] || { print -u2 '교재 서버가 응답하지 않습니다.'; exit 1; }
fi
print "AndroidAtlas  $url"
[[ "${1:-}" == "--serve-only" ]] || open "$url"
if [[ -n "${server:-}" ]]; then
  print '서버를 종료하려면 이 창에서 Control+C를 누르세요.'
  wait "$server"
fi
