"""정준영 · 2026-12-18 · 검수 목록이 있는 실습을 기본 Atlas 리더에 연결한다."""
from hashlib import sha256
from io import BytesIO
import json
from pathlib import Path
import re
import tomllib
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

import imagesize
from atlas.compiler import compile_book
from atlas.site import reader_files


def verified_files(root, entries):
    files = {}
    for name, info in entries.items():
        path = root / name
        if (Path(name).is_absolute() or ".." in Path(name).parts
                or path.resolve() != path or "\\" in name):
            raise ValueError(f"허용하지 않는 경로 {name}")
        data = path.read_bytes()
        if len(data) != info["bytes"] or sha256(data).hexdigest() != info["sha256"]:
            raise ValueError(f"검수본과 다릅니다. {name}")
        files[name] = data
    return files


def project_zip(files, plan, variant):
    prefix = f"book/practice/{plan['project']}/{variant}/"
    folder = plan["folder"]
    package_dir = plan["package"].replace(".", "/")
    output = BytesIO()
    with ZipFile(output, "w") as archive:
        for name in sorted(key for key in files if key.startswith(prefix)):
            relative = name.removeprefix(prefix)
            if {"build", ".gradle", ".idea", ".kotlin", "local.properties"} & set(Path(relative).parts):
                raise ValueError(f"로컬 설정 또는 빌드 결과가 포함됐습니다. {name}")
            entry = ZipInfo(folder + "/" + relative, date_time=(2026, 12, 17, 0, 0, 0))
            entry.create_system = 3
            entry.external_attr = (0o100755 if relative == "gradlew" else 0o100644) << 16
            archive.writestr(entry, files.pop(name), compress_type=ZIP_DEFLATED)
        for needed in ("gradlew", "settings.gradle.kts", "gradle/wrapper/gradle-wrapper.jar",
                       f"app/src/main/java/{package_dir}/MainActivity.kt"):
            archive.getinfo(folder + "/" + needed)
    return output.getvalue()


def mp4_box(data, kind):
    # mdat 안의 우연한 문자열과 구별하도록 같은 깊이의 상자만 순회한다.
    while len(data) >= 8:
        size = int.from_bytes(data[:4])
        header = 8
        if size == 1:
            size = int.from_bytes(data[8:16])
            header = 16
        elif size == 0:
            size = len(data)
        if not header <= size <= len(data):
            break
        if data[4:8] == kind:
            return data[header:size]
        data = data[size:]
    raise ValueError(f"MP4 상자를 읽을 수 없습니다. {kind!r}")


def movie_seconds(movie):
    header = mp4_box(mp4_box(memoryview(movie), b"moov"), b"mvhd")
    # mvhd 버전 1에서는 생성 시각, 수정 시각, 재생 길이가 64비트다.
    if not header or header[0] not in (0, 1):
        raise ValueError("MP4 재생 길이 형식을 확인하세요.")
    width = 8 if header[0] else 4
    offset = 4 + 2 * width
    scale = int.from_bytes(header[offset:offset + 4])
    ticks = int.from_bytes(header[offset + 4:offset + 4 + width])
    if len(header) < offset + 4 + width or not scale or ticks in (0, 2 ** (width * 8) - 1):
        raise ValueError("MP4 재생 길이가 없습니다.")
    return ticks / scale


def movie_ratio(movie):
    # 실습 MP4의 첫 트랙은 영상이다. tkhd의 마지막 두 값은 16.16 고정소수점이다.
    track = mp4_box(mp4_box(memoryview(movie), b"moov"), b"trak")
    header = mp4_box(track, b"tkhd")
    width, height = int.from_bytes(header[-8:-4]), int.from_bytes(header[-4:])
    if not width or not height:
        raise ValueError("첫 영상 트랙의 화면 크기를 확인하세요.")
    return f"{width / 65536:g} / {height / 65536:g}"


def attach_project(root, release_path, sections, assets, playlist):
    project = release_path.stem.removesuffix("-release")
    plan = tomllib.loads((release_path.parent / f"{project}.toml").read_text())
    if project != plan["project"] or not re.fullmatch(r"[a-zA-Z][a-zA-Z0-9]*", plan["folder"]):
        raise ValueError(f"프로젝트 식별자 또는 폴더 이름 확인 필요. {project}")
    release = json.loads(release_path.read_text())
    verified = verified_files(root, release["files"])
    # P00을 읽던 독자의 기존 다운로드 주소를 유지한다.
    download = "downloads/" if project == "p00" else f"downloads/{project}/"
    elapsed = 0
    for index, step in enumerate(plan["steps"], 1):
        key = step["id"]
        if key in playlist or key != f"{project}-{index}":
            raise ValueError(f"단계 ID 중복 또는 순서 오류. {key}")
        section = sections[key]
        if section["prerequisites"] != step["topics"]:
            raise ValueError(f"기초 지식 연결을 확인하세요. {key}")
        shots = {}
        for shot in step["shots"]:
            path = "assets/" + shot["id"] + ".jpg"
            if path not in section["html"] or assets[path] != verified.pop("book/" + path):
                raise ValueError(f"본문에 대응하는 사진이 없습니다. {key} {path}")
            size = imagesize.get(BytesIO(assets[path]))
            if min(size) <= 0:
                raise ValueError(f"사진 크기를 읽을 수 없습니다. {path}")
            shots[path] = shot.get("reference")
        clips = []
        playlist[key] = dict(project=project, start=elapsed, title=plan["title"], folder=plan["folder"], download=download,
                             number=index, total=len(plan["steps"]), clips=clips, shots=shots)
        positions = set()
        for clip in step["clips"]:
            slug = clip["id"]
            if not re.fullmatch(r"[a-z0-9-]+", slug):
                raise ValueError(slug)
            heading = clip.get("heading")
            if heading:
                if "poster" in clip or section["html"].count(f">{heading}</h2>") != 1:
                    raise ValueError(f"영상 위치의 소제목을 확인하세요. {key} {slug}")
                location = heading
                position = {"heading": heading}
            else:
                # 한 장면만 있으면 첫 사진 자리를 쓴다. 여러 장면은 원고 순서에 의존하지 않는다.
                shot = clip.get("poster") or (step["shots"][0]["id"] if len(step["clips"]) == 1 else None)
                path = f"assets/{shot}.jpg"
                if path not in shots or shots[path]:
                    raise ValueError(f"영상 미리보기 사진을 확인하세요. {key} {slug}")
                location = path
                position = {"poster": path}
            if location in positions:
                raise ValueError(f"영상 위치 중복. {key} {slug}")
            positions.add(location)
            for suffix in ("mp4", "vtt"):
                name = f"media/{slug}.{suffix}"
                if name in assets:
                    raise ValueError(f"영상 또는 자막 경로 중복. {name}")
                assets[name] = verified.pop(name)
            movie = assets[f"media/{slug}.mp4"]
            clips.append({**release["clips"][slug], "id": slug, "start": elapsed,
                          "ratio": movie_ratio(movie), **position})
            elapsed += movie_seconds(movie)
        playlist[key]["end"] = elapsed
    for variant in ("starter", "solution"):
        assets[download + variant + ".zip"] = project_zip(verified, plan, variant)
    if verified:
        raise ValueError(f"연결되지 않은 검수 파일 {list(verified)}")


def build_site(root: Path) -> dict[str, bytes]:
    root = root.resolve()
    book, assets = compile_book(root / "book")
    sections = {s["id"]: s for s in book["sections"]}
    playlist = {}
    for release in sorted((root / "production").glob("p[0-9][0-9]-release.json")):
        attach_project(root, release, sections, assets, playlist)
    expected = {key for key in sections if re.fullmatch(r"p\d+-\d+", key)}
    if expected != playlist.keys():
        raise ValueError(f"실습 원고와 검수 자료가 다릅니다. {expected ^ playlist.keys()}")
    # 한 실습에 여러 심화 주제가 연결돼도 촬영 순서와 선수 지식은 그대로 둔다.
    for topic in sections.values():
        if not topic["id"].startswith("v"):
            continue
        for key in topic["applications"]:
            if key in playlist:
                step = sections[key]
                if topic["id"] not in step["prerequisites"] + step["related"]:
                    step["related"].append(topic["id"])
    web_files = ("reader-extension.js", "reader-extension.css", "reading-tools.js", "study-navigation.js",
                 "video-player.js", "highlight-c.min.js", "highlight-cpp.min.js", "highlight-cmake.min.js",
                 "highlight-rust.min.js")
    extensions = {name: (root / "web" / name).read_text() for name in web_files}
    extensions["reader-extension.js"] = (
        "const lessons = " + json.dumps(playlist, ensure_ascii=False) + "\n"
        + extensions["reader-extension.js"])
    reader = reader_files(book, extensions=extensions)
    if duplicates := reader.keys() & assets.keys():
        raise ValueError(f"리더와 실습 자료의 이름이 겹칩니다. {duplicates}")
    return reader | assets
