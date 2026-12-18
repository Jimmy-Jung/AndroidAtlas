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
from markdown_it import MarkdownIt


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
        dimensions = {}
        for shot in step["shots"]:
            path = "assets/" + shot["id"] + ".jpg"
            if path not in section["html"] or assets[path] != verified.pop("book/" + path):
                raise ValueError(f"본문에 대응하는 사진이 없습니다. {key} {path}")
            size = imagesize.get(BytesIO(assets[path]))
            if min(size) <= 0:
                raise ValueError(f"사진 크기를 읽을 수 없습니다. {path}")
            dimensions[path] = size
        clips = []
        playlist[key] = dict(project=project, start=elapsed, title=plan["title"], folder=plan["folder"], download=download,
                             number=index, total=len(plan["steps"]), clips=clips, dimensions=dimensions)
        for clip in step["clips"]:
            slug = clip["id"]
            if not re.fullmatch(r"[a-z0-9-]+", slug):
                raise ValueError(slug)
            for suffix in ("mp4", "vtt"):
                name = f"media/{slug}.{suffix}"
                if name in assets:
                    raise ValueError(f"영상 또는 자막 경로 중복. {name}")
                assets[name] = verified.pop(name)
            clips.append({**release["clips"][slug], "id": slug, "start": elapsed})
            elapsed += movie_seconds(assets[f"media/{slug}.mp4"])
        playlist[key]["end"] = elapsed
    for variant in ("starter", "solution"):
        assets[download + variant + ".zip"] = project_zip(verified, plan, variant)
    if verified:
        raise ValueError(f"연결되지 않은 검수 파일 {list(verified)}")


def learning_path(path: Path, section_ids: set[str]) -> dict[str, str]:
    """장 번호와 학습 진도에 포함하지 않는 앞부분의 독립 원고를 읽는다."""
    source = re.sub(r"^<!--[^\n]*-->\s*", "", path.read_text(encoding="utf-8"))
    heading, _, body = source.partition("\n")
    if not heading.startswith("# ") or not body.strip():
        raise ValueError(f"{path.name}의 제목과 본문을 확인하세요.")
    markdown = MarkdownIt("commonmark", {"html": False})
    tokens = markdown.parse(body)
    destinations = {f"#book/{key}" for key in section_ids}
    for block in tokens:
        for token in block.children or []:
            if token.type == "link_open" and token.attrGet("href") not in destinations:
                raise ValueError(f"{path.name}에 연결할 수 없는 주소가 있습니다. {token.attrGet('href')}")
    return {"title": heading[2:].strip(), "html": markdown.renderer.render(tokens, markdown.options, {})}


def build_site(root: Path) -> dict[str, bytes]:
    root = root.resolve()
    book, assets = compile_book(root / "book")
    sections = {s["id"]: s for s in book["sections"]}
    book["learningPath"] = learning_path(root / "book/learning-path.md", {*sections, book["intro"]["id"]})
    playlist = {}
    for release in sorted((root / "production").glob("p[0-9][0-9]-release.json")):
        attach_project(root, release, sections, assets, playlist)
    expected = {key for key in sections if re.fullmatch(r"p\d+-\d+", key)}
    if expected != playlist.keys():
        raise ValueError(f"실습 원고와 검수 자료가 다릅니다. {expected ^ playlist.keys()}")
    web_files = ("reader-extension.js", "reader-extension.css", "reading-tools.js", "study-navigation.js",
                 "highlight-kotlin.min.js",
                 "highlight-swift.min.js", "highlight-xml.min.js", "highlight-java.min.js",
                 "highlight-sql.min.js")
    extensions = {name: (root / "web" / name).read_text() for name in web_files}
    extensions["reader-extension.js"] = (
        "const lessons = " + json.dumps(playlist, ensure_ascii=False) + "\n"
        + extensions["reader-extension.js"])
    reader = reader_files(book, extensions=extensions)
    if duplicates := reader.keys() & assets.keys():
        raise ValueError(f"리더와 실습 자료의 이름이 겹칩니다. {duplicates}")
    return reader | assets
