# iOS 개발자를 위한 AndroidAtlas 설계 근거

<!-- Author: JunyoungJung · Created: 2026-12-17 -->

Swift로 앱을 만들어 본 개발자가 Android Studio에서 첫 앱을 실행하고, 화면과 데이터가 예상과 다르게 바뀌었을 때 원인을 찾아 수정하는 과정을 다룬다. **지식 교재 20권에서는 Android를 체계적으로 공부하고, P00~P13에서는 앱을 만들며 그 지식을 사용한다.** 권수와 프로젝트 순서는 [AndroidAtlas 저술 계획](02_plan.md)에서 정했다.

조사 기록은 [공식 문서와 도구 환경](research/web.md), [개발자의 질문](research/community.md), [실습 교육 연구](research/papers.md), [샘플 코드와 TutorAtlas](research/code.md)에 나누어 두었다. 아래에서 자료의 관찰과 교재에 적용할 판단을 구분한다.

## 1. 전체 흐름을 먼저 보고, 필요한 만큼 배우기

**관찰 · 웹과 코드**　Google의 [Android Basics with Compose](https://developer.android.com/courses/android-basics-compose/course?hl=ko)는 Kotlin과 개발 환경부터 시작한다. [첫 앱 실습](https://developer.android.com/codelabs/basic-android-kotlin-compose-first-app?hl=ko)은 기본 Kotlin 지식을 전제로 한다. [TutorAtlas의 학습 경로](https://github.com/Jimmy-Jung/TutorAtlas/blob/f27834fec30735794e4a1cb228841d503ad27a2b/README.md#어디서-시작할까)는 실습 도중 기초 개념을 확인하고 원래 자리로 돌아올 수 있게 한다.

**교재 설계**　첫 화면에서 완성 앱의 동작과 그 동작에 관여하는 코드를 연결한다. 예를 들어 할 일 하나를 완료하면 입력이 처리되고 저장한 목록과 화면 필터가 다시 만나 목록이 달라진다. 처음부터 이 과정 전체를 구현할 필요는 없다. 다음 네 단계로 읽는다.

1. **전체**　완성 화면에서 이번에 바꿀 동작을 찾는다. 20권의 목차에서 관련 기술과 미뤄도 되는 주제를 구별한다.
2. **최소 기초**　이번 수정을 읽는 데 필요한 Kotlin 표현, Android 개념, Studio 조작을 짧게 익힌다.
3. **실습**　실행 결과를 예측하고 코드를 바꾼다. 같은 조건에서 다시 실행해 차이를 설명한다.
4. **필요할 때 심화**　다른 구현이 유리한 조건이나 실패 원인을 해당 권에서 찾는다. 돌아올 위치는 프로젝트 번호와 실습 단계로 표시한다.

## 2. 프로젝트의 난이도를 높이는 기준

| 프로젝트 | 앞 단계에 더하는 어려움과 완료 판단 | 근거가 된 관찰 |
|---|---|---|
| P00 Hello Android · P01 프로필 카드 | 생성된 코드를 읽고 문구와 배치를 직접 바꾼다. Preview와 에뮬레이터에서 결과를 각각 확인한다. | [웹](research/web.md) 첫 앱은 빈 Activity 템플릿에서 출발한다. [개발자 질문](research/community.md) 예제와 IDE가 다를 때 파일과 사용처를 찾는 데 어려움이 있었다. |
| P02 계산기 · P03 단위 변환기 | 연산과 화면 입력을 분리해 검사한다. 빈칸, 숫자가 아닌 문자열, 0을 넣고 서로 다른 결과를 설명한다. | [웹](research/web.md) Kotlin의 널 허용 여부와 Android의 로컬·계측 테스트 구분을 함께 다룬다. |
| P04 할 일 · P05 메모장 · P06 가계부 | 작성 중인 값, 저장한 원본, 필터로 보이는 목록을 구별한다. 회전·편집 취소·재실행 뒤 무엇이 남아야 하는지 먼저 정한다. | [코드](research/code.md) TasksViewModel은 목록과 필터를 결합한다. [Kotlin 공식 문서](https://kotlinlang.org/docs/data-classes.html)에서 설명하는 얕은 복사는 중첩된 가변 목록을 공유할 수 있다. |
| P07 도서 검색 · P08 날씨 | 네트워크 지연과 갱신 실패를 추가한다. 이전 데이터가 남은 경우와 첫 조회가 실패한 경우를 구별한다. | [코드](research/code.md) Now in Android는 로컬 목록 관찰과 원격 동기화를 분리한다. |
| P09 사진 일기 · P10 음악 · P11 동영상 | 사진 선택을 취소하거나 재생 중 홈으로 이동한 뒤 앱과 시스템에서 가능한 동작을 확인한다. | [웹](research/web.md) 사진 선택 도구는 고른 항목에 접근하게 한다. [코드](research/code.md) Media3 데모의 서비스와 AntennaPod의 컨트롤러는 서로 다른 역할을 보여 준다. |
| P12 AI 채팅 · P13 학습 앱 | 답변 중단과 복귀를 재현하고 목록·저장·재생을 종합한다. 앱 시작과 스크롤은 각각 측정한다. | [코드](research/code.md) TutorAtlas는 두 플랫폼에서 같은 답변 순번을 다룬다. [웹](research/web.md) Macrobenchmark는 배포 환경에 가까운 디버깅 불가 빌드를 권한다. |

**순서에 관한 판단**　공식 과정은 5단원에서 통신, 6단원에서 저장을 소개한다. AndroidAtlas에서는 기기만으로 재현할 수 있는 저장과 편집 문제를 먼저 다룬다. 이후 통신을 추가하면 독자는 P08에서 마지막 날씨가 보이는 이유와 갱신이 실패한 이유를 따로 추적할 수 있다.

## 3. iOS 경험으로 예측하고 Android에서 검증하기

[개발자 질문 세 건](research/community.md)은 독자가 품을 만한 가설을 고르는 자료다. API의 실제 동작은 공식 설명과 예제 실행으로 대조한다.

- **편집을 취소했는데 태그는 왜 바뀌었을까?**　[Swift 개발자의 질문](https://stackoverflow.com/questions/75916106/are-kotlin-data-classes-value-types-or-reference-type)처럼 값 복사를 예상해 본다. P05에서 같은 객체를 대입한 경우와 `copy()`로 편집본을 만든 경우를 비교한다. 제목을 교체하는 연산과 공유된 가변 목록에 태그를 넣는 연산을 구분해야 차이를 설명할 수 있다.
- **스위치 변경을 부모가 거절하면 무엇이 표시될까?**　[SwiftUI 앱 이식 사례](https://stackoverflow.com/questions/79231552/is-it-ok-to-pass-mutablestatet-as-parameter-to-a-composable)에서는 상태를 직접 전달해도 스위치가 동작했다. 변경을 거절하는 조건을 추가하고, 자식이 보낸 요청과 부모가 돌려준 값, 요약 문구를 순서대로 관찰한다.
- **돌아온 화면은 어디부터 답변을 이어 받을까?**　[TutorAtlas의 Swift·Kotlin 실습](research/code.md)은 같은 V4 서버를 쓰며 기존 Android 화면은 View로 작성됐다. P12에서 동일한 순번을 Compose에도 입력한다. 서버를 켜기 전에는 중복·누락 판정을, 연결한 뒤에는 실제 복귀 동작을 확인한다. Jetchat의 화면 상태 코드만으로 재연결 동작을 설명할 수는 없다.

## 4. 기술을 선택할 때 비교할 조건

아래는 [공식 문서](research/web.md)와 [코드 조사](research/code.md)에서 뽑은 비교 과제다. 같은 입력을 유지하고 한 조건씩 바꾼다.

| 선택할 기술 | 양쪽을 비교하는 질문 | 판단할 때 볼 것 |
|---|---|---|
| Compose에 View 포함 · 기존 View에 Compose 포함 | 기존 화면과 새 프로필 카드 중 어느 쪽을 유지해야 하는가? | `AndroidView`의 생성·갱신과 `ComposeView`의 구성 해제 시점 |
| 작은 UI 상태 복원 · 기기 저장 | 작성 중인 문구와 저장한 할 일은 언제까지 남아야 하는가? | [UI 상태 저장 문서](https://developer.android.com/develop/ui/compose/state-saving)를 참고해 Activity 재생성, 시스템의 프로세스 종료 후 복원, 다시 실행을 나눠 기록 |
| 화면에서 재생 관리 · 서비스에서 재생 관리 | 홈으로 나간 뒤에도 음악과 동영상이 각각 계속 재생되어야 하는가? | 화면을 닫았을 때의 재생 여부, 시스템 제어, 세션과 플레이어 해제 시점 |
| Kotlin 연산 · JNI로 C++ 호출 | 기존 네이티브 라이브러리를 사용해야 할 때 무엇이 추가되는가? | 선택 실습에서 P02의 같은 입력을 사용하고 연산 결과, ABI, 로드 실패를 구분 |

## 5. 독자가 따라 하고 다시 찾을 수 있는 실습

**관찰 · 논문**　[2017년 도구 학습 연구](https://doi.org/10.22152/programming-journal.org/2017/1/17)의 학부생 42명 중 두 매체를 함께 받은 집단은 처음 배울 때 영상, 다시 찾을 때 글을 선호했다. [2020년 프로그래밍 입문 연구](https://doi.org/10.1186/s40594-020-00222-7)에서 단계의 목적을 표시한 집단 120명과 기존 예제 집단 145명의 일주일 이내 퀴즈 평균은 각각 48%와 41%였다. 이후 응시한 시험의 평균 점수 차이(75% 대 72%)는 통계적으로 유의하지 않았다. [두 연구의 조건과 한계](research/papers.md)를 함께 읽어야 한다.

**제작 제안**　P04의 한 단계를 ‘회전 후에도 작성 중인 문구 유지하기’로 정한다. 아래 자료를 같은 소스와 기기 조건으로 맞춘다.

- **본문과 스크린샷**에는 수정할 파일, 회전 전 입력값, 회전 뒤 기대 화면을 남긴다. 독자가 영상을 다시 보지 않고도 현재 단계를 찾을 수 있어야 한다.
- **IDE 영상**에는 중단점을 설정하고 Activity가 다시 만들어졌는지 확인하는 과정을 담는다. **기기 영상**에는 같은 문구로 회전 전후를 비교하는 장면을 담는다.
- **독립 과제**에서는 예제에 없던 선택 항목도 복원해 본다. 이 추가 연습을 마치면 [P04의 독립 과제](projects.md#p04)로 이어진다. 회전만 확인했다면 프로세스 종료 후 복원은 미확인으로 남긴다.

## 예제용 기준표

| 항목 | 2026-12-17 확인값 | 제작할 때 기록할 값 |
|---|---|---|
| Android Studio | [공식 안정판 안내](https://developer.android.com/studio/releases)는 Rabbit 3 2026.2.3, 이 Mac 설치본의 `Info.plist`는 2026.1 | 실제 촬영한 버전과 빌드 번호, 템플릿 이름, 메뉴 경로 |
| Android SDK | 설치된 플랫폼 중 Android 17의 API 수준은 37.0 | 프로젝트의 `minSdk`, `compileSdk`, `targetSdk`와 실행 기기의 API 수준을 각각 기록 |
| Kotlin과 Compose | 첫 앱 Codelab은 `Empty Activity`와 최소 API 24를 예로 사용 | 생성한 프로젝트의 Kotlin, Compose BOM 사용 여부와 버전, AGP, Gradle Wrapper, Gradle JDK |
| Media3 | 공식 시작 예제의 `media3-exoplayer`는 1.11.1 | P10과 P11에서 실제로 해석된 모듈별 버전과 재생한 미디어 형식 |
| NDK | 설치본 중 r28c의 패키지 버전은 28.2.13676358 | 선택 실습에 사용한 `ndkVersion`, CMake 버전, 기기 ABI |

설치 정보는 앱과 SDK의 메타데이터에서 읽었다. 이 단계에서는 샘플을 빌드하거나 기기에서 실행하지 않았다. 제작 시 같은 소스에서 빌드와 실행을 확인한 조합을 해당 실습의 재현 기준으로 남긴다.

## 6. 참고문헌과 확인 시점

| 조사 기록 | 원자료와 기준 시점 | 다시 확인할 때 |
|---|---|---|
| [웹 · 공식 자료](research/web.md) | Google Android Developers와 Kotlin 문서, 2026-12-17 조회. 도구 버전은 위 표 기준 | 촬영 전 템플릿, 메뉴와 실제 해석된 의존성 대조 |
| [커뮤니티 · 개발자 질문](research/community.md) | Stack Overflow의 미사용 import(2019), 데이터 클래스(2023), 상태 전달(2024), 2026-12-17 조회 | 당시 화면과 현재 Studio 표시 구분 |
| [논문 · 교육 연구](research/papers.md) | Käfer·Kulesz·Wagner(2017), Margulieux·Morrison·Decker(2020), 2026-12-17 조사 정리 | 연구 대상과 평가 과제를 교재 시범 결과와 구분 |
| [코드 · 샘플과 실제 앱](research/code.md) | 2026-12-17 확인. Architecture Samples `ee66e15`, Now in Android `2982e63`, Media3 `8c6678b`, AntennaPod `3ba7f7d`, Compose Samples `924e1b5`, TutorAtlas `f27834f` | 원문 링크의 커밋과 파일 범위를 기준으로 비교 |

## 7. 조사 한계

세 질문은 한 사이트에서 고른 개별 사례다. 두 연구는 경력 iOS 개발자가 Android를 배우는 상황을 직접 실험하지 않았다. 적정 영상 길이와 스크린샷의 독립 효과도 이 자료에서 정할 수 없다. 시범 실습에서는 독자가 다음 날 필요한 단계를 다시 찾는지, 설명을 걷어 낸 응용 과제까지 완수하는지 따로 관찰할 필요가 있다.

샘플 코드 조사는 특정 커밋의 파일을 읽은 범위다. P00~P13의 실행 성공, 실기기 동작, 촬영 품질과 성능 수치는 제작 단계에서 별도로 검증해야 한다.
