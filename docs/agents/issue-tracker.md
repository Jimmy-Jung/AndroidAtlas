<!-- Author: JunyoungJung · Created: 2026-12-17 -->

# GitHub Issues

명세와 작업은 `Jimmy-Jung/AndroidAtlas`의 GitHub Issues에서 관리한다.
세션의 첫 이슈 생성 전에 `gh repo view --json nameWithOwner`로 대상을 확인한다.

- 게시와 조회에는 `gh issue create`, `gh issue view`, `gh issue list`를 쓴다.
- 하위 이슈는 `--parent`, 선행 이슈는 `--blocked-by`로 연결한다.
- 기존 이슈는 `gh issue edit`으로 연결하거나 라벨을 변경한다.
- 선행 이슈가 모두 닫히면 작업을 시작할 수 있다.
- 종료 이유는 `gh issue comment`로 남기고 `gh issue close`로 닫는다.

## Pull requests as a triage surface

**PRs as a request surface: no.**

## Wayfinding

`wayfinder:map` 이슈 아래에 유형별 하위 이슈를 둔다.
유형은 `wayfinder:research`, `wayfinder:prototype`, `wayfinder:grilling`, `wayfinder:task`다.
담당자와 열린 선행 이슈가 없는 열린 항목을 지도 순서대로 고른다.
자신을 담당자로 지정하고 결과를 댓글에 남긴 뒤 닫는다.
지도 이슈의 `Decisions so far`에 결론과 링크를 추가한다.
