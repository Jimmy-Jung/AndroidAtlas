<!-- Author: 정준영 · Created: 2026-12-17 · Updated: 2026-12-21 -->

# AndroidAtlas

**iOS 개발자가 직접 앱을 만들면서 Android를 배우는 한국어 교재**다. 첫 프로젝트에서는 같은 Kotlin 함수가 Studio 미리보기와 에뮬레이터에서 서로 다른 인사말을 보여 주는 이유를 추적한다.

## 웹 교재 읽기

**[https://jimmy-jung.github.io/AndroidAtlas/](https://jimmy-jung.github.io/AndroidAtlas/#book/intro)**에서 설치 없이 읽는다. `main`에 원고가 올라오면 [Pages 워크플로](.github/workflows/pages.yml)가 교재를 다시 빌드해 배포한다.

로컬에서 고친 원고를 확인할 때는 macOS에서 Python 3와 uv를 사용한다. 이 Mac에 지정한 외장 SSD를 연결하고 [Start.command](Start.command)를 실행하면 `http://127.0.0.1:8786/`에서 열린다.

[들어가며](https://jimmy-jung.github.io/AndroidAtlas/#book/intro)에서 아래로 스크롤하면 [이 책의 구성과 학습 경로](https://jimmy-jung.github.io/AndroidAtlas/#path)와 첫 실습 1.1절이 차례로 이어진다. 목차에서 원하는 글로 바로 이동할 수도 있다. 아래 표의 실습 이름을 누르면 각 프로젝트의 첫 단계가 열린다. 소스와 실행 기록은 로컬 서버 없이도 볼 수 있다.

1. P00은 Android Studio에서 새 앱을 만드는 과정부터 따라간다. P01부터는 각 실습 상단에서 **시작 코드**를 내려받아 압축을 풀고 `settings.gradle.kts`가 있는 폴더를 연다. 앞 프로젝트의 완성본은 필요 없다.
2. 첫 단계의 **전체 진행 영상**을 재생하면 한국어 자막이 있는 단계별 영상이 차례로 이어진다. 시간표에서 시작 시각을 누르면 해당 장면부터 재생되고, 옆의 **절 읽기** 링크를 누르면 그 단계의 본문으로 이동한다. 한 장면만 다시 볼 때는 해당 절의 본문에서 바로 재생한다.
3. **완성 코드**는 다른 폴더에 풀어 자신의 결과와 대조한다. 예를 들어 P02에서 `12 +`를 입력하고 기기를 돌린 뒤 `3 =`을 눌러 본다. Xcode에서 완성본의 `iOS/KeyCalc.xcodeproj`를 열면 같은 입력을 SwiftUI와 UIKit에서 비교할 수 있다. P04의 SwiftUI 비교판은 `iOS/TaskPair.xcodeproj`로 연다.

## 프로젝트별 실습과 소스

| 실습 첫 단계 | 직접 해 볼 일 | 소스 | 실행과 촬영 기록 |
|---|---|---|---|
| [P00 Hello Android](https://jimmy-jung.github.io/AndroidAtlas/#book/p00-1) | 미리보기와 가상 기기에 서로 다른 인사말 띄우기 | [시작](book/practice/p00/starter/) · [완성](book/practice/p00/solution/) | [Preview와 설치 앱](docs/production/p00-result.md) |
| [P01 프로필 카드](https://jimmy-jung.github.io/AndroidAtlas/#book/p01-1) | 이메일이 없는 카드에서 연락처 여백 없애기 | [시작](book/practice/p01/starter/) · [완성](book/practice/p01/solution/) | [글꼴과 접근성](docs/production/p01-result.md) |
| [P02 정수 계산기](https://jimmy-jung.github.io/AndroidAtlas/#book/p02-1) | 회전 전 입력한 식을 이어서 계산하기 | [시작](book/practice/p02/starter/) · [완성](book/practice/p02/solution/) | [다섯 화면의 키 입력](docs/production/p02-result.md) |
| [P03 단위 변환기](https://jimmy-jung.github.io/AndroidAtlas/#book/p03-1) | 아주 짧은 길이가 0으로 보이는 원인 찾기 | [시작](book/practice/p03/starter/) · [완성](book/practice/p03/solution/) | [반올림 경계값](docs/production/p03-result.md) |
| [P04 할 일](https://jimmy-jung.github.io/AndroidAtlas/#book/p04-1) | 제목이 같은 두 항목 중 하나만 완료하기 | [시작](book/practice/p04/starter/) · [완성](book/practice/p04/solution/) | [목록과 DB](docs/production/p04-result.md) |
| [P05 메모장](https://jimmy-jung.github.io/AndroidAtlas/#book/p05-1) | 취소한 태그가 원본에 남는 이유 찾기 | [시작](book/practice/p05/starter/) · [완성](book/practice/p05/solution/) | [원본과 초안](docs/production/p05-result.md) |
| [P06 가계부](https://jimmy-jung.github.io/AndroidAtlas/#book/p06-1) | 월말 지출을 수정하고 이체 실패 복구하기 | [시작](book/practice/p06/starter/) · [완성](book/practice/p06/solution/) | [월 합계와 잔액](docs/production/p06-result.md) |
| [P07 도서 검색](https://jimmy-jung.github.io/AndroidAtlas/#book/p07-1) | 늦게 온 초판이 개정판을 덮지 않게 하기 | [시작](book/practice/p07/starter/) · [완성](book/practice/p07/solution/) | [요청과 응답 순서](docs/production/p07-result.md) |
| [P08 날씨](https://jimmy-jung.github.io/AndroidAtlas/#book/p08-1) | 위치 권한 없이 도시를 고르고 저장한 날씨 읽기 | [시작](book/practice/p08/starter/) · [완성](book/practice/p08/solution/) | [도시와 관측 시각](docs/production/p08-result.md) |
| [P09 사진 일기](https://jimmy-jung.github.io/AndroidAtlas/#book/p09-1) | 사진을 보존하고 다른 크기의 화면에서 같은 획 그리기 | [시작](book/practice/p09/starter/) · [완성](book/practice/p09/solution/) | [사진과 획 좌표](docs/production/p09-result.md) |
| [P10 음악 플레이어](https://jimmy-jung.github.io/AndroidAtlas/#book/p10-1) | 곡을 바꾸고 앱을 떠나도 재생이 이어지는지 확인하기 | [시작](book/practice/p10/starter/) · [완성](book/practice/p10/solution/) | [두 곡과 재생 세션](docs/production/p10-result.md) |
| [P11 동영상 플레이어](https://jimmy-jung.github.io/AndroidAtlas/#book/p11-1) | 화면을 돌리고 영상별 재생 위치 복원하기 | [시작](book/practice/p11/starter/) · [완성](book/practice/p11/solution/) | [프레임과 자막](docs/production/p11-result.md) |
| [P12 AI 채팅](https://jimmy-jung.github.io/AndroidAtlas/#book/p12-1) | 답변이 끊긴 뒤 빠진 순번부터 이어 받기 | [시작](book/practice/p12/starter/) · [완성](book/practice/p12/solution/) | [질문과 응답 순번](docs/production/p12-result.md) |
| [P13 학습 앱](https://jimmy-jung.github.io/AndroidAtlas/#book/p13-1) | 강의별로 진도와 필기, 질문을 따로 복원하기 | [시작](book/practice/p13/starter/) · [완성](book/practice/p13/solution/) | [강의 전환과 재연결](docs/production/p13-result.md) |

## 어디서 시작할까?

- **Android Studio가 처음이라면** [P00 첫 실행](https://jimmy-jung.github.io/AndroidAtlas/#book/p00-1)에서 설치와 기기 선택부터 읽는다. [첫 학습 경로](docs/paths.md)에서 필요한 Kotlin과 Compose의 범위를 확인한다.
- **iOS 경험과 비교해 보고 싶다면** [P02 계산기](https://jimmy-jung.github.io/AndroidAtlas/#book/p02-1)에서 같은 입력을 다섯 구현에 넣는다. [비교 기준](docs/ios.md)에서 UI 도구와 언어 중 무엇을 바꿀지 정한다.
- **실무에서 겪는 문제부터 보고 싶다면** [P07 검색 응답 역전](https://jimmy-jung.github.io/AndroidAtlas/#book/p07-1), [P11 재생 위치 복원](https://jimmy-jung.github.io/AndroidAtlas/#book/p11-1), [P12 답변 이어 받기](https://jimmy-jung.github.io/AndroidAtlas/#book/p12-1) 중 하나를 고른다.

## 전체 과정 설계

[전체 지식맵과 학습 경로](docs/paths.md) · [20권 100장 목차](docs/volumes.md) · [14개 프로젝트 명세](docs/projects.md) · [iOS 비교](docs/ios.md)

웹 교재에는 P00부터 P13까지의 실습과 각 단계에서 참조하는 [기초 지식](book/content/02-기초%20지식/)을 실었다. [20권 100장 목차](docs/volumes.md)는 전체 저술 계획이다.

### 실습 본편 6장

| 장 | 프로젝트 | 다음 단계로 넘어가는 기준 |
|---|---|---|
| 1. 프로젝트 생성과 실행 | [P00 Hello Android](docs/projects.md#p00) | Preview와 설치한 앱을 구분하고 중단점에서 내 값을 읽는다. |
| 2. 입력과 화면 | [P01 프로필 카드](docs/projects.md#p01) · [P02 계산기](docs/projects.md#p02) · [P03 단위 변환기](docs/projects.md#p03) | 낯선 입력 하나를 추가하고 화면과 함수의 결과를 검사한다. |
| 3. 저장과 복원 | [P04 할 일](docs/projects.md#p04) · [P05 메모장](docs/projects.md#p05) · [P06 가계부](docs/projects.md#p06) | 초안, 저장한 원본, 화면에 표시한 합계를 따로 확인한다. |
| 4. 외부 데이터 | [P07 도서 검색](docs/projects.md#p07) · [P08 날씨](docs/projects.md#p08) · [P09 사진 일기](docs/projects.md#p09) | 지연 응답, 권한 거부, 선택 취소를 재현하고 복구한다. |
| 5. 재생과 대화 | [P10 음악](docs/projects.md#p10) · [P11 동영상](docs/projects.md#p11) · [P12 AI 채팅](docs/projects.md#p12) | 화면 복귀와 사용자 중지의 차이를 재생 위치와 응답 순번으로 설명한다. |
| 6. 종합 프로젝트 | [P13 학습 앱](docs/projects.md#p13) | [통합 시나리오 6개](docs/projects.md#integration)로 기능 간 충돌과 출시 준비 상태를 점검한다. |

P00~P12는 따로 시작할 수 있는 프로젝트다. P13은 앞에서 익힌 동작을 하나의 앱에 통합한다. 실습에서 낯선 개념을 만나면 연결된 기초 지식을 읽고 같은 단계로 돌아온다. 예를 들어 [P02 계산기 3단계](https://jimmy-jung.github.io/AndroidAtlas/#book/p02-3)에서 [V08.2 Compose가 값을 기억하는 범위](https://jimmy-jung.github.io/AndroidAtlas/#book/v08-2)로 이동할 수 있다.

## 교재 제작과 검수

[프로젝트별 촬영 계획과 검증 기록](docs/production/README.md) · [Atlas 확장](docs/production/atlas.md) · [촬영과 검수](docs/production/evidence.md)

[P00 촬영 계획](production/p00.toml)은 5단계에 스크린샷 8장과 영상 7개를 배정한다. [전용 집필 스킬](skills/android-atlas-author/SKILL.md)은 프로젝트 명세와 지식 교재의 연결을 확인하는 검사기를 포함한다. 다음 명령으로 각 장면과 촬영 대상을 볼 수 있다.

```sh
python3 -B skills/android-atlas-author/scripts/check_plan.py production/p00.toml --list
```

## 설계와 근거

| 문서 | 살펴볼 내용 |
|---|---|
| [저술 계획](docs/02_plan.md) | 독자, 제목 후보, 장별 목표와 분량, 편집 원칙 |
| [조사 종합](docs/01_reference.md) | 공식 교육 과정과 다른 순서를 택한 이유, 근거의 한계 |
| [공식 자료](docs/research/web.md) · [오픈소스](docs/research/code.md) | 문서와 개발 환경의 확인 시점, 참고한 코드와 커밋 |
| [개발자 질문](docs/research/community.md) · [교육 연구](docs/research/papers.md) | iOS 개발자가 겪은 혼란, 영상과 본문의 역할 |
| [계획 검토 기록](docs/03_review_log.md) | 초안에서 발견한 문제와 수정 내역 |
