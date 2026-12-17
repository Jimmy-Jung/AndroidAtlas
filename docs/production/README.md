<!-- Author: JunyoungJung · Created: 2026-12-17 -->

# AndroidAtlas 제작 시스템

[전체 설계](../../README.md) · [Atlas 확장](atlas.md) · [촬영과 검수](evidence.md) · [전용 집필 스킬](../../skills/android-atlas-author/SKILL.md)

## 프로젝트별 촬영 계획과 검증 기록

계획에는 독자가 볼 장면과 예상 결과를, 기록에는 실제로 관찰한 결과와 확인하지 못한 조건을 적는다. [실습 첫 단계와 소스](../../README.md#프로젝트별-실습과-소스)에서 같은 번호의 앱을 찾을 수 있다.

| 프로젝트 | 촬영 계획 | 실행과 촬영 기록 | 배포 파일과 해시 |
|---|---|---|---|
| P00 Hello Android | [계획](../../production/p00.toml) | [Preview와 설치 앱](p00-result.md) | [목록](../../production/p00-release.json) |
| P01 프로필 카드 | [계획](../../production/p01.toml) | [글꼴과 접근성](p01-result.md) | [목록](../../production/p01-release.json) |
| P02 정수 계산기 | [계획](../../production/p02.toml) | [다섯 화면의 키 입력](p02-result.md) | [목록](../../production/p02-release.json) |
| P03 단위 변환기 | [계획](../../production/p03.toml) | [반올림 경계값](p03-result.md) | [목록](../../production/p03-release.json) |
| P04 할 일 | [계획](../../production/p04.toml) | [목록과 DB](p04-result.md) | [목록](../../production/p04-release.json) |
| P05 메모장 | [계획](../../production/p05.toml) | [원본과 초안](p05-result.md) | [목록](../../production/p05-release.json) |
| P06 가계부 | [계획](../../production/p06.toml) | [월 합계와 잔액](p06-result.md) | [목록](../../production/p06-release.json) |
| P07 도서 검색 | [계획](../../production/p07.toml) | [요청과 응답 순서](p07-result.md) | [목록](../../production/p07-release.json) |
| P08 날씨 | [계획](../../production/p08.toml) | [도시와 관측 시각](p08-result.md) | [목록](../../production/p08-release.json) |
| P09 사진 일기 | [계획](../../production/p09.toml) | [사진과 획 좌표](p09-result.md) | [목록](../../production/p09-release.json) |
| P10 음악 플레이어 | [계획](../../production/p10.toml) | [두 곡과 재생 세션](p10-result.md) | [목록](../../production/p10-release.json) |
| P11 동영상 플레이어 | [계획](../../production/p11.toml) | [프레임과 자막](p11-result.md) | [목록](../../production/p11-release.json) |
| P12 AI 채팅 | [계획](../../production/p12.toml) | [질문과 응답 순번](p12-result.md) | [목록](../../production/p12-release.json) |
| P13 학습 앱 | [계획](../../production/p13.toml) | [강의 전환과 재연결](p13-result.md) | [목록](../../production/p13-release.json) |

## 한 단계가 교재가 되기까지

```text
프로젝트 명세와 지식 목차
         ↓
촬영 계획 검사 ── 오류 → 설계 문서와 계획을 대조한 뒤 다시 검사
         ↓
시작본 → 기능 구현 → 빌드·실행 → 실제 관찰과 기대값 비교
            ↑                        │
            └──── 차이가 있으면 원인 확인 ┘
                                     ↓ 일치
소스 판본 고정 → 화면·영상 수집 → 원고에 코드와 장면 연결
                                     ↓
다시 따라 하기 ← 원고·코드·영상 검토 → 로컬 출판 후보
```

| 단계 | 사용할 기준 | 다음 단계로 넘길 결과 |
|---|---|---|
| 요구사항 정리 | [프로젝트별 완료 기준](../projects.md)과 [비교 구현](../ios.md) | 공통 입력, 예상 화면, 독립 과제 |
| 계획 | [촬영 계획](../../production/p00.toml)과 [지식 교재](../volumes.md) | 단계·개념·장면의 대응표 |
| 구현 및 검증 | [제작과 검수](evidence.md) | 재현 가능한 시작본·완성본, 실행과 설치 기록 |
| 집필 | [저술 계획](../02_plan.md), book-writer의 chapter-writing·fact-check | 조작 설명과 근거, 실제 소스를 참조하는 원고 |
| 웹 변환 | [Atlas 연결](atlas.md)과 atlas-author | 목차, 본문, 자료 목록을 결합한 로컬 정적 사이트 |
| 최종 검수 | 새 작업 사본, 동일 입력, 다른 입력으로 해 보는 독립 과제 | 다시 따라 할 수 있는 범위와 미확인 조건 |

## P00 촬영 순서

각 단계에 하나의 목적을 둔다. 영상에서는 조작 순서를, 스크린샷에서는 독자가 멈춰서 대조할 위치와 결과를 보여 준다. 같은 단계의 두 촬영 대상이 서로 다른 증거를 제공한다.

| 단계 | 독자가 확인할 것 | 정지 화면 | 영상 |
|---|---|---|---|
| [1. SDK 준비](../projects.md#p00-1) | 설치한 SDK와 필요한 도구 | SDK Manager | 설치 및 기존 환경 진입 |
| [2. 프로젝트 생성](../projects.md#p00-2) | 템플릿, 동기화 결과, 선택 기기 | 템플릿·실행 대상 | 생성·AVD 선택 2개 |
| [3. 인사말 수정](../projects.md#p00-3) | 실제 호출부에서 전달하는 값 | 호출부와 함수 | 선언 이동과 수정 |
| [4. Preview와 Run](../projects.md#p00-4) | 미리보기 전용 인자와 설치 앱의 문구 | IDE·기기 각각 한 장 | IDE 비교·에뮬레이터 실행 2개 |
| [5. 디버깅](../projects.md#p00-5) | 실행 중인 변수와 대상 프로세스 | 변수·Logcat | 중단점과 실행 재개 |

**파일럿 자료** · 5단계, 스크린샷 8장, 영상 7개. 제작자는 두 번째 앱을 실행하고 로그와 문구를 대조했다. 처음 보는 독자의 독립 과제 수행은 별도 평가 대상이다.

## 집필 스킬과 검사기

프로젝트의 `skills/android-atlas-author`가 원본이다. Codex의 `.agents/skills`와 Claude의 `.claude/skills`에 같은 이름으로 연결했다. 전역 설정은 바꾸지 않는다.

> $android-atlas-author P00 4단계의 촬영 계획과 지식 교재 복귀 링크를 검토해 줘. 실제로 찍은 자료와 촬영 예정 자료를 구분해 줘.

루트에서 Python 3.11 이상으로 실행한다. 표준 라이브러리만 사용한다.

```sh
python3 -B skills/android-atlas-author/scripts/check_plan.py production/p00.toml --list
```

- `--list`를 빼면 합계만 출력한다. 종료 코드 0은 **제작 계획** 검사 통과를 뜻한다. 계획이 잘못됐거나 읽히지 않으면 0 이외의 코드와 이유가 나온다.
- 새 프로젝트도 구현별로 같은 형식의 파일을 만들어 경로를 전달한다. [검사기](../../skills/android-atlas-author/scripts/check_plan.py)는 [프로젝트 명세](../projects.md)의 번호 목록과 [지식 교재](../volumes.md)의 표를 직접 읽는다. 문서 형식을 변경하면 추출 규칙도 함께 점검한다.
- 장면 키는 `구현/단계/장면`으로 정한다. 예를 들어 `compose/p00-4/preview`와 `compose/p00-4/run`은 서로 다른 장면이다. 장면 제목이 달라져도 키를 유지한다. Studio, 에뮬레이터, 실기기, Xcode, iOS Simulator는 각각 `studio`, `emulator`, `device`, `xcode`, `simulator`로 적는다.
- 실제 소스와 영상이 일치하는지, 화질과 화면 내용이 충분한지, 시연을 보고 과제를 마칠 수 있는지는 [별도로 검수](evidence.md)한다.

## 이번 단계의 확인 범위

정상 계획을 검사한 뒤 메모리에서 순서 변경, 단계 누락, 장면 ID 중복, 잘못된 장면 경로, 잘못된 지식 연결, 촬영 대상 오류, 빈 조작 목록, 복귀 링크 누락, 영상 계획 누락을 각각 주입했다. 검사기는 아홉 경우를 모두 거부했다. [패키지 확인 결과](atlas.md)에는 Kotlin 인용과 영상 연결의 제약을 기록했다.
