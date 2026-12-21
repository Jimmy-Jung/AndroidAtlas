"""P13 내부 테스트를 흉내 내는 CI 연습. Play에 연결하지 않는다. 정준영 · 2026-12-21"""
import argparse
from pathlib import Path
from xml.etree import ElementTree


# 실제 versionCode 1과 구분한 모의 관찰 기록. 시간은 밀리초 단위다.
CANDIDATES = {
    101: {"jvm": 12, "in_b": [], "resume": None},
    102: {"jvm": 12, "in_b": [("A", 30000, "key2")], "resume": ("A", 30000)},
}
EXPECTED = [("A", 30000, "key2")]


def assess(record):
    errors = []
    if record.get("jvm") != 12:
        errors.append("JVM")
    if record.get("in_b") != EXPECTED:
        errors.append("BOOKMARK_IN_B")
    if record.get("resume") != ("A", 30000):
        errors.append("RETURN_TO_A")
    return errors


def inspect_sources():
    """소스에 새 권한이 생기면 고지를 다시 검토한다. 병합 APK는 별도 확인한다."""
    main = Path(__file__).resolve().parents[2] / "book/practice/p13/solution/app/src/main"
    root = ElementTree.parse(main / "AndroidManifest.xml").getroot()
    if any(child.tag.startswith("uses-permission") for child in root):
        raise SystemExit("P13 소스 권한이 바뀌었습니다. 병합 결과와 고지를 다시 확인하세요.")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    mode = parser.add_mutually_exclusive_group(required=True)
    mode.add_argument("--check", action="store_true")
    mode.add_argument("--version", type=int, choices=sorted(CANDIDATES))
    args = parser.parse_args()
    inspect_sources()
    if args.check:
        expected = {101: ["BOOKMARK_IN_B", "RETURN_TO_A"], 102: []}
        actual = {code: assess(record) for code, record in CANDIDATES.items()}
        if actual != expected or assess({}) != ["JVM", "BOOKMARK_IN_B", "RETURN_TO_A"]:
            raise SystemExit(f"모의 판정 불일치 {actual}")
        print("모의 101 보류, 102 통과, 기록 누락 보류 확인")
        return 0
    record = CANDIDATES[args.version]
    errors = assess(record)
    print(args.version, record)
    print("HOLD " + ", ".join(errors) if errors else "PASS")
    return int(bool(errors))


if __name__ == "__main__":
    raise SystemExit(main())
