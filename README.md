<!-- Author: 정준영 · Created: 2026-12-17 · Updated: 2026-12-21 -->

# [![AndroidAtlas](docs/images/android-atlas.svg)](https://jimmy-jung.github.io/AndroidAtlas/#book/intro)

**iOS 개발자를 위한 한국어 Android 실습 교재**

Swift로 작은 앱을 만들어 봤다면 Android가 처음이어도 시작할 수 있습니다. Kotlin과 Jetpack Compose로 **14개 앱**을 만들며 iOS에서 익힌 방식이 Android에서도 통하는지 직접 확인합니다.

**[웹 교재 열기](https://jimmy-jung.github.io/AndroidAtlas/#book/intro)** · [학습 순서](#학습-순서) · [실습 준비](#실습-시작하기)

## 어떤 앱을 만드나요?

화면이 바뀌어도 사용자가 하던 일을 어떻게 이어 갈 수 있을까요? 아래 실행 화면을 누르면 각 실습이 열립니다.

<p align="center">
  <a href="https://jimmy-jung.github.io/AndroidAtlas/#book/p02-1"><img src="book/assets/p02-keys.jpg" width="29%" alt="P02 정수 계산기에 12 + 3을 입력한 화면"></a>
  <a href="https://jimmy-jung.github.io/AndroidAtlas/#book/p07-1"><img src="book/assets/p07-revised.jpg" width="31.6%" alt="P07 도서 검색에서 Kotlin의 개정판이 표시된 화면"></a>
  <a href="https://jimmy-jung.github.io/AndroidAtlas/#book/p11-2"><img src="book/assets/p11-a30.jpg" width="32%" alt="P11 동영상 플레이어에서 30초에 멈춰 파도 자막을 확인하는 화면"></a>
</p>

- **정수 계산기**에서 `12 +`를 입력하고 화면을 돌려 보세요. 이어서 `3 =`을 누르면 15가 나올까요? SwiftUI와 UIKit에서도 같은 키를 눌러 결과를 비교합니다.
- **도서 검색**에서는 같은 책을 두 번 검색합니다. 먼저 요청한 초판이 뒤늦게 도착해도 개정판이 화면에 남도록 만듭니다.
- **동영상 플레이어**에서는 영상 두 편을 번갈아 보며 각각 멈춘 곳에서 이어 재생합니다.

마지막에는 **강의를 보며 필기하고 질문하는 학습 앱**을 만듭니다. 다른 강의로 옮긴 사이에 도착한 답변도 원래 강의로 돌아오면 읽을 수 있어야 합니다.

## 웹 교재 사용법

[![3.3절 실제 학습 화면. 왼쪽에는 목차, 본문 위에는 시작 코드와 완성 코드, 오른쪽에는 이 절과 연결된 기초 지식이 있습니다.](docs/images/reader.png)](https://jimmy-jung.github.io/AndroidAtlas/#book/p02-3)

1. **먼저 결과를 봅니다.** 각 장 첫 페이지의 ‘전체 진행 영상’에서 원하는 시각을 누릅니다. 옆의 ‘절 읽기’를 누르면 해당 장면의 코드와 설명이 열립니다.
2. **코드를 바꿔 봅니다.** 시작 코드를 고쳐 실행한 뒤, 같은 입력을 완성 코드에도 넣어 결과를 비교합니다.
3. **막히면 원리를 찾아봅니다.** ‘학습 도구 → 기초 지식’에서 지금 읽는 절과 관련된 설명을 엽니다. 창을 닫으면 실습으로 돌아옵니다.

[계산기 실습 미리 보기](https://jimmy-jung.github.io/AndroidAtlas/#book/p02-1) · 한국어 자막 영상에서 **0:16**을 누르면 화면을 돌리는 장면부터 볼 수 있습니다.

## 학습 순서

**1부 실습 · 14장**

한 장에 앱 하나를 만듭니다. 앞 장의 완성 코드가 없어도 원하는 앱부터 시작할 수 있습니다.

| 주제 | 만드는 앱 |
|---|---|
| 1장 · 첫 실행 | Hello Android |
| 2~4장 · 입력과 화면 | 프로필 카드, 정수 계산기, 단위 변환기 |
| 5~7장 · 저장과 복원 | 할 일, 메모장, 가계부 |
| 8~10장 · 외부 데이터 | 도서 검색, 날씨, 사진 일기 |
| 11~13장 · 재생과 대화 | 음악 플레이어, 동영상 플레이어, AI 채팅 |
| 14장 · 종합 실습 | 학습 앱 |

**2부 기초 지식 · 20장, 100절**

[지식맵](https://jimmy-jung.github.io/AndroidAtlas/#map)에서 실습과 연결된 원리를 찾아 읽습니다. 계산기에서 식이 사라졌다면 [화면이 값을 기억하는 동안](https://jimmy-jung.github.io/AndroidAtlas/#book/v08-2)을 읽고 같은 입력을 다시 시험해 보세요. 화면 밖에서 일어나는 일이 궁금하면 [앱 프로세스의 시작](https://jimmy-jung.github.io/AndroidAtlas/#book/v05-1)이나 [Kotlin과 C++의 연결](https://jimmy-jung.github.io/AndroidAtlas/#book/v17-2)부터 살펴볼 수 있습니다.

## 실습 시작하기

- **먼저 둘러보려면** 브라우저에서 [교재와 학습 경로](https://jimmy-jung.github.io/AndroidAtlas/#path)를 여세요. 설치 없이 본문과 영상을 볼 수 있습니다.
- **Android Studio가 처음이라면** [1장 Hello Android](https://jimmy-jung.github.io/AndroidAtlas/#book/p00-1)에서 Mac에 개발 환경을 준비하고 가상 기기로 첫 앱을 실행하세요.
- **원하는 앱부터 만들려면** 아래에서 장을 고르세요. 2장부터는 **시작 코드** ZIP을 풀고 `settings.gradle.kts`가 있는 폴더를 Android Studio에서 열면 됩니다.

<a id="프로젝트별-실습과-소스"></a>

<details>
<summary>코드 사용법과 실습별 준비물</summary>

- 한 장 안에서는 앞 절에서 수정한 파일을 이어 씁니다. 중간부터 시작한다면 절 첫머리의 준비 조건을 먼저 확인하세요. **완성 코드**는 비교할 수 있도록 별도 폴더에 풉니다.
- **iOS 비교판**은 Xcode에서 엽니다. 3장 계산기는 `iOS/KeyCalc.xcodeproj`, 5장 할 일은 `iOS/TaskPair.xcodeproj`입니다.
- **로컬 서버**를 실행할 때 8장 도서 검색은 Python 3.9 이상, 13장 AI 채팅은 Python 3.10 이상이 필요합니다. AI 채팅은 예제 서버로 응답을 재현하므로 AI 계정이나 API 키가 필요 없습니다.

</details>

<details>
<summary>장별 실습 바로가기 · 시작 코드 · 완성 코드 · 실행 기록</summary>

| 실습 첫 페이지 | 소스 | 실행 기록 |
|---|---|---|
| [1장 · Hello Android](https://jimmy-jung.github.io/AndroidAtlas/#book/p00-1) | [시작](book/practice/p00/starter/) · [완성](book/practice/p00/solution/) | [Preview와 설치 앱](docs/production/p00-result.md) |
| [2장 · 프로필 카드](https://jimmy-jung.github.io/AndroidAtlas/#book/p01-1) | [시작](book/practice/p01/starter/) · [완성](book/practice/p01/solution/) | [글꼴과 접근성](docs/production/p01-result.md) |
| [3장 · 정수 계산기](https://jimmy-jung.github.io/AndroidAtlas/#book/p02-1) | [시작](book/practice/p02/starter/) · [완성](book/practice/p02/solution/) | [다섯 화면의 키 입력](docs/production/p02-result.md) |
| [4장 · 단위 변환기](https://jimmy-jung.github.io/AndroidAtlas/#book/p03-1) | [시작](book/practice/p03/starter/) · [완성](book/practice/p03/solution/) | [반올림 경계값](docs/production/p03-result.md) |
| [5장 · 할 일](https://jimmy-jung.github.io/AndroidAtlas/#book/p04-1) | [시작](book/practice/p04/starter/) · [완성](book/practice/p04/solution/) | [목록과 DB](docs/production/p04-result.md) |
| [6장 · 메모장](https://jimmy-jung.github.io/AndroidAtlas/#book/p05-1) | [시작](book/practice/p05/starter/) · [완성](book/practice/p05/solution/) | [원본과 초안](docs/production/p05-result.md) |
| [7장 · 가계부](https://jimmy-jung.github.io/AndroidAtlas/#book/p06-1) | [시작](book/practice/p06/starter/) · [완성](book/practice/p06/solution/) | [월 합계와 잔액](docs/production/p06-result.md) |
| [8장 · 도서 검색](https://jimmy-jung.github.io/AndroidAtlas/#book/p07-1) | [시작](book/practice/p07/starter/) · [완성](book/practice/p07/solution/) | [요청과 응답 순서](docs/production/p07-result.md) |
| [9장 · 날씨](https://jimmy-jung.github.io/AndroidAtlas/#book/p08-1) | [시작](book/practice/p08/starter/) · [완성](book/practice/p08/solution/) | [도시와 관측 시각](docs/production/p08-result.md) |
| [10장 · 사진 일기](https://jimmy-jung.github.io/AndroidAtlas/#book/p09-1) | [시작](book/practice/p09/starter/) · [완성](book/practice/p09/solution/) | [사진과 획 좌표](docs/production/p09-result.md) |
| [11장 · 음악 플레이어](https://jimmy-jung.github.io/AndroidAtlas/#book/p10-1) | [시작](book/practice/p10/starter/) · [완성](book/practice/p10/solution/) | [두 곡과 재생 세션](docs/production/p10-result.md) |
| [12장 · 동영상 플레이어](https://jimmy-jung.github.io/AndroidAtlas/#book/p11-1) | [시작](book/practice/p11/starter/) · [완성](book/practice/p11/solution/) | [프레임과 자막](docs/production/p11-result.md) |
| [13장 · AI 채팅](https://jimmy-jung.github.io/AndroidAtlas/#book/p12-1) | [시작](book/practice/p12/starter/) · [완성](book/practice/p12/solution/) | [질문과 응답 순번](docs/production/p12-result.md) |
| [14장 · 학습 앱](https://jimmy-jung.github.io/AndroidAtlas/#book/p13-1) | [시작](book/practice/p13/starter/) · [완성](book/practice/p13/solution/) | [강의 전환과 재연결](docs/production/p13-result.md) |

</details>

<details>
<summary>교재 설계와 제작 자료</summary>

- [학습 경로](docs/paths.md) · [프로젝트별 요구사항](docs/projects.md) · [iOS 비교 범위](docs/ios.md)
- [저술 계획](docs/02_plan.md) · [20권 100장 기획 목차](docs/volumes.md) · [검토 기록](docs/03_review_log.md) — 기획 목차와 현재 웹 교재의 장 번호는 다릅니다.
- [조사 종합](docs/01_reference.md) · [공식 자료](docs/research/web.md) · [오픈소스](docs/research/code.md) · [개발자 질문](docs/research/community.md) · [교육 연구](docs/research/papers.md)
- [프로젝트별 촬영 계획과 검증 기록](docs/production/README.md) · [Atlas 확장](docs/production/atlas.md) · [촬영과 검수](docs/production/evidence.md) · [집필 스킬](skills/android-atlas-author/SKILL.md)

첫 앱의 [촬영 계획](production/p00.toml)에 담긴 장면과 촬영 대상은 다음 명령으로 확인합니다.

```sh
python3 -B skills/android-atlas-author/scripts/check_plan.py production/p00.toml --list
```

원고를 수정한 뒤 로컬에서 확인하려면 macOS에서 Python 3와 uv를 준비하고 지정된 외장 SSD를 연결한 뒤 [Start.command](Start.command)를 실행합니다. 미리보기 주소는 `http://127.0.0.1:8786/`입니다. `main`에 원고를 올리면 [Pages 워크플로](.github/workflows/pages.yml)가 교재를 빌드하고 배포합니다.

</details>

---

<sub>Android 로봇은 Google에서 제작하여 공유한 저작물을 복제하거나 수정한 것으로 <a href="https://creativecommons.org/licenses/by/3.0/">크리에이티브 커먼즈 3.0 저작자 표시 라이선스</a>의 약관에 따라 사용되었습니다.</sub>
