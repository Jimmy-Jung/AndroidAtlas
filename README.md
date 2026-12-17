<!-- Author: JunyoungJung · Created: 2026-12-17 -->

# AndroidAtlas

**iOS 개발자가 직접 앱을 만들면서 Android를 배우는 한국어 교재**다. 첫 프로젝트에서는 같은 Kotlin 함수가 Studio 미리보기와 에뮬레이터에서 서로 다른 인사말을 보여 주는 이유를 추적한다.

## 웹 교재 읽기

이 Mac에서 지정한 외장 SSD를 연결하고 [Start.command](Start.command)를 실행하면 로컬 교재가 열린다. Python 3와 uv를 사용한다. 이미 열려 있다면 아래 링크로 바로 이동할 수 있다.

[교재 첫 화면](http://127.0.0.1:8786/#book/intro) · [P00 첫 실행](http://127.0.0.1:8786/#book/p00-1) · [P01 프로필 카드](http://127.0.0.1:8786/#book/p01-1) · [응원 카운터](http://127.0.0.1:8786/#book/p01-4) · [P02 계산기](http://127.0.0.1:8786/#book/p02-1) · [P03 단위 변환기](http://127.0.0.1:8786/#book/p03-1) · [P04 할 일](http://127.0.0.1:8786/#book/p04-1)

1. 실습 상단에서 **시작 코드**를 내려받아 압축을 푼다. Android Studio에서 각 실습의 `HelloAndroid`, `ProfileCard`, `KeyCalc`, `LengthLab`, `TaskPair` 폴더를 연다. P02의 iOS 비교판은 완성 코드의 `iOS/KeyCalc.xcodeproj`를 Xcode에서 연다. P04의 SwiftUI 비교판은 완성 코드에서 `iOS/TaskPair.xcodeproj`를 연다.
2. 각 사진 아래의 재생 표시를 눌러 자막이 있는 영상을 연다. 모르는 용어는 학습 도구의 기초 지식에서 읽는다.
3. **완성 코드**는 다른 폴더에 풀어 자신의 결과와 대조한다. P00에서는 새 앱의 프로세스를 찾고 P01에서는 이메일이 없을 때 연락처가 차지하던 여백을 없애 본다.

교재에는 [실습 22절과 기초 지식 25절](book/content/), 사진 34장과 한국어 자막 영상 25개를 실었다.

| 실습 | 단계 | 프로젝트 | 실행과 촬영 기록 |
|---|---|---|---|
| P00 Hello Android | 환경 준비부터 디버깅까지 5단계 | [시작](book/practice/p00/starter/) · [완성](book/practice/p00/solution/) | [Preview와 설치 앱 대조](docs/production/p00-result.md) |
| P01 프로필 카드 | 배치, 리소스, 글꼴과 테마, 응원 횟수와 접근성 4단계 | [시작](book/practice/p01/starter/) · [완성](book/practice/p01/solution/) | [같은 카드로 두 사람 비교](docs/production/p01-result.md) |
| P02 정수 계산기 | 키 입력, 계산과 오류, 회전 복원, 다섯 화면 비교 4단계 | [시작](book/practice/p02/starter/) · [완성](book/practice/p02/solution/) | [다섯 화면의 입력과 디버거 기록](docs/production/p02-result.md) |
| P03 단위 변환기 | 숫자 입력, 단위 선택, 양방향 변환, 반올림 검사 4단계 | [시작](book/practice/p03/starter/) · [완성](book/practice/p03/solution/) | [경계값 실패와 수정 과정](docs/production/p03-result.md) |
| P04 할 일 | 동명 항목, 완료와 필터, 상세와 초안, Room 저장, 세 구현 비교 5단계 | [시작](book/practice/p04/starter/) · [완성](book/practice/p04/solution/) | [목록과 DB 대조](docs/production/p04-result.md) |

## 전체 과정 설계

[전체 지식맵과 학습 경로](docs/paths.md) · [20권 100장 목차](docs/volumes.md) · [14개 프로젝트 명세](docs/projects.md) · [iOS 비교](docs/ios.md)

## 2단계 제작 시스템

[제작 절차와 P00 촬영 순서](docs/production/README.md) · [Atlas 확장](docs/production/atlas.md) · [촬영과 검수](docs/production/evidence.md)

[P00 촬영 계획](production/p00.toml)은 5단계에 스크린샷 8장과 영상 7개를 배정한다. [전용 집필 스킬](skills/android-atlas-author/SKILL.md)은 프로젝트 명세와 지식 교재의 연결을 확인하는 검사기를 포함한다. 다음 명령으로 각 장면과 촬영 대상을 볼 수 있다.

```sh
python3 -B skills/android-atlas-author/scripts/check_plan.py production/p00.toml --list
```

## 어디서 시작할까?

- **Android Studio가 처음이라면** [P00 첫 실행](docs/projects.md#p00)에서 설치와 기기 선택부터 읽는다. [첫 학습 경로](docs/paths.md)에서 필요한 Kotlin과 Compose의 범위를 확인한다.
- **iOS 경험과 비교해 보고 싶다면** [P02 계산기](docs/projects.md#p02)에서 같은 입력을 다섯 구현에 넣는다. [비교 기준](docs/ios.md)에서 UI 도구와 언어 중 무엇을 바꿀지 정한다.
- **실무에서 겪는 문제부터 보고 싶다면** [P07 검색 응답 역전](docs/projects.md#p07), [P11 재생 위치 복원](docs/projects.md#p11), [P12 답변 이어 받기](docs/projects.md#p12) 중 하나를 고른다.

## 실습 본편 6장

| 장 | 프로젝트 | 다음 단계로 넘어가는 기준 |
|---|---|---|
| 1. 프로젝트 생성과 실행 | [P00 Hello Android](docs/projects.md#p00) | Preview와 설치한 앱을 구분하고 중단점에서 내 값을 읽는다. |
| 2. 입력과 화면 | [P01 프로필 카드](docs/projects.md#p01) · [P02 계산기](docs/projects.md#p02) · [P03 단위 변환기](docs/projects.md#p03) | 낯선 입력 하나를 추가하고 화면과 함수의 결과를 검사한다. |
| 3. 저장과 복원 | [P04 할 일](docs/projects.md#p04) · [P05 메모장](docs/projects.md#p05) · [P06 가계부](docs/projects.md#p06) | 초안, 저장한 원본, 화면에 표시한 합계를 따로 확인한다. |
| 4. 외부 데이터 | [P07 도서 검색](docs/projects.md#p07) · [P08 날씨](docs/projects.md#p08) · [P09 사진 일기](docs/projects.md#p09) | 지연 응답, 권한 거부, 선택 취소를 재현하고 복구한다. |
| 5. 재생과 대화 | [P10 음악](docs/projects.md#p10) · [P11 동영상](docs/projects.md#p11) · [P12 AI 채팅](docs/projects.md#p12) | 화면 복귀와 사용자 중지의 차이를 재생 위치와 응답 순번으로 설명한다. |
| 6. 종합 프로젝트 | [P13 학습 앱](docs/projects.md#p13) | [통합 시나리오 6개](docs/projects.md#integration)로 기능 간 충돌과 출시 준비 상태를 점검한다. |

P00~P12는 따로 시작할 수 있는 프로젝트다. P13은 앞에서 익힌 동작을 하나의 앱에 통합한다. 각 프로젝트의 **먼저 → 구현 중 → 더 깊이** 링크로 지식 교재를 찾아간다. V08.2는 8권 2장, P02는 계산기 프로젝트를 가리킨다.

## 설계와 근거

| 문서 | 살펴볼 내용 |
|---|---|
| [저술 계획](docs/02_plan.md) | 독자, 제목 후보, 장별 목표와 분량, 편집 원칙 |
| [조사 종합](docs/01_reference.md) | 공식 교육 과정과 다른 순서를 택한 이유, 근거의 한계 |
| [공식 자료](docs/research/web.md) · [오픈소스](docs/research/code.md) | 문서와 개발 환경의 확인 시점, 참고한 코드와 커밋 |
| [개발자 질문](docs/research/community.md) · [교육 연구](docs/research/papers.md) | iOS 개발자가 겪은 혼란, 영상과 본문의 역할 |
| [계획 검토 기록](docs/03_review_log.md) | 초안에서 발견한 문제와 수정 내역 |

**현재 범위** · P00부터 P04까지 웹 교재에서 직접 실습할 수 있다. P05~P13과 20권 전체 목차는 학습 과정 설계에 포함된다.
