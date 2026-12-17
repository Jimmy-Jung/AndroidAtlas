# Author: JunyoungJung · Created: 2026-12-17
"""촬영 계획의 단계·지식 링크·장면 식별자를 원래 교재 설계와 대조한다."""
import argparse
from pathlib import Path
import re
import sys
import tomllib

ROOT = Path(__file__).resolve().parents[3]


def require(valid, message):
    if not valid:
        raise ValueError(message)


def fields(record, names, where):
    require(isinstance(record, dict), f"{where} 항목 형식 오류")
    for name in names.split():
        value = record.get(name)
        require(isinstance(value, str) and value.strip(), f"{where}의 {name} 확인")


def check(plan, projects, volumes):
    fields(plan, "project variant title goal challenge", "계획")
    project = plan["project"]
    variant = plan["variant"]
    require(re.fullmatch(r"p\d{2}", project), "프로젝트 ID 확인")
    require(re.fullmatch(r"[a-z][a-z0-9-]*", variant), "구현 ID 확인")
    pattern = rf'^\d+\. <a id="({project}-\d+)"></a>(.*)$'
    expected = re.findall(pattern, projects, re.M)
    steps = plan.get("steps")
    require(expected and isinstance(steps, list), f"{project} 실습 단계가 없음")
    require(all(isinstance(s, dict) for s in steps), "steps의 각 항목은 표여야 함")
    ids = [s.get("id") for s in steps]
    require(ids == [key for key, _ in expected] and len(set(ids)) == len(ids),
            f"{project} 단계 ID 또는 순서가 projects.md와 다름")
    rows = {}
    for key, body in re.findall(r'<a id="(v\d+-\d+)"></a>(.*)', volumes):
        require(key not in rows, f"{key} 지식 장 중복")
        rows[key] = body
    scenes = {}
    for step, (key, body) in zip(steps, expected):
        fields(step, "title start expect recovery", key)
        actions = step.get("actions")
        require(isinstance(actions, list) and actions and
                all(isinstance(a, str) and a.strip() for a in actions), f"{key} 조작 순서 확인")
        topics = re.findall(r"volumes\.md#(v\d+-\d+)\)", body)
        require(topics and step.get("topics") == topics, f"{key} 지식 장 연결 확인")
        for topic in topics:
            require(f"projects.md#{key})" in rows.get(topic, ""), f"{topic} → {key} 복귀 링크 확인")
        for kind in ("shots", "clips"):
            items = step.get(kind)
            require(isinstance(items, list) and items, f"{key}에 {kind} 계획 없음")
            for item in items:
                fields(item, "id surface label", key)
                require(re.fullmatch(r"[a-z][a-z0-9-]*", item["id"]), f"{key} 장면 ID 확인")
                require(item["surface"] in {"studio", "emulator", "device", "xcode", "simulator", "browser"},
                        f"{key} 촬영 대상 확인")
                name = f"{variant}/{key}/{item['id']}"
                require(name not in scenes, f"{name} 장면 ID 중복")
                scenes[name] = kind, item["surface"], item["label"]
    return scenes


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("plan", type=Path, help="production/p00.toml 형태의 촬영 계획")
    parser.add_argument("--list", action="store_true", help="촬영 순서대로 장면 목록 출력")
    args = parser.parse_args()
    try:
        plan = tomllib.loads(args.plan.read_text(encoding="utf-8"))
        docs = ROOT / "docs"
        scenes = check(plan, (docs / "projects.md").read_text(encoding="utf-8"),
                       (docs / "volumes.md").read_text(encoding="utf-8"))
    except (ValueError, OSError) as error:
        print(f"계획 검사 실패 · {error}", file=sys.stderr)
        return 1
    if args.list:
        for name, (kind, surface, label) in scenes.items():
            print(f"{name} · {kind} · {surface} · {label}")
    shots = sum(kind == "shots" for kind, _, _ in scenes.values())
    print(f"{plan['project']} · {len(plan['steps'])}단계 · 스크린샷 {shots}개 · "
          f"영상 {len(scenes)-shots}개 · 계획 일치 (촬영 및 실행 결과는 검사하지 않음)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
