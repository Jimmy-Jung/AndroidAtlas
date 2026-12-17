# Android 실습 순서를 정하는 데 참고한 공식 자료

<!-- Author: JunyoungJung · Created: 2026-12-17 -->

2026-12-17에 Kotlin과 Android 공식 문서 15건을 확인했다. 아래 표에서 왼쪽은 문서가 설명하는 동작이고 오른쪽은 iOS 개발자를 위한 실습 제안이다. 프로젝트 번호와 순서는 AndroidAtlas에서 정했다.

## 처음 실행한 화면에서 저장과 통신까지

| 공식 자료에서 확인한 내용 | 교재에서 직접 해 볼 일 |
|---|---|
| Google의 [Android Basics with Compose](https://developer.android.com/courses/android-basics-compose/course?hl=ko)는 첫 앱, UI, 목록, 탐색과 구조를 거쳐 5단원에서 통신, 6단원에서 저장을 다룬다. | P04 할 일부터 P06 가계부까지는 기기에 저장한 데이터로 연습한다. P07 도서 검색과 P08 날씨에서 네트워크 지연과 실패를 추가해 저장 오류와 구별한다. |
| [첫 앱 Codelab](https://developer.android.com/codelabs/basic-android-kotlin-compose-first-app?hl=ko)은 기본 Kotlin 지식을 전제로 `Empty Activity`에서 시작해 Compose Preview로 결과를 확인한다. | P00 Hello Android에서 생성된 파일을 열고 글자를 바꾼다. Preview에서 확인한 뒤 에뮬레이터에 설치해 같은 화면을 찾는다. P01 프로필 카드에서는 독자가 직접 문구와 배치를 바꾼다. |
| Kotlin의 [널 안전성](https://kotlinlang.org/docs/null-safety.html) 문서는 `String`과 `String?`이 허용하는 값을 구분한다. | P03 단위 변환기에서 빈 입력, 숫자가 아닌 입력, 숫자 0을 차례로 넣는다. Swift Optional을 떠올리며 변환 실패와 값 0을 언제 구별해야 할지 설명한다. |
| [Compose UI 상태 저장](https://developer.android.com/develop/ui/compose/state-saving) 문서는 작은 UI 상태를 복원하는 방법과 시스템이 프로세스를 종료하는 경우를 설명한다. | P04에서 작성 중인 문구와 저장한 할 일을 나눈다. 화면 회전으로 Activity가 재생성된 경우와 시스템이 백그라운드 프로세스를 종료한 뒤 복원한 경우를 따로 기록한다. |
| Kotlin [데이터 클래스](https://kotlinlang.org/docs/data-classes.html)의 `copy()`는 얕은 복사다. 복사한 객체가 원본의 가변 목록을 공유할 수 있다. | P05 메모장에서 제목과 태그를 바꾸고 편집을 취소한다. 제목만 되돌아온다면 디버거로 두 메모가 가리키는 태그 목록을 확인한다. |

## 기존 화면과 기기 기능을 연결하는 시점

| 공식 자료에서 확인한 내용 | 교재에서 직접 해 볼 일 |
|---|---|
| [Compose에 View 넣기](https://developer.android.com/develop/ui/compose/migrate/interoperability-apis/views-in-compose)는 `AndroidView`의 생성과 갱신을 구분한다. [View에 Compose 넣기](https://developer.android.com/develop/ui/compose/migrate/interoperability-apis/compose-in-views)는 `ComposeView`의 구성 해제 시점을 다룬다. | SwiftUI와 UIKit을 함께 쓴 경험을 출발점으로 삼는다. 같은 프로필 카드를 두 방향으로 넣어 보고, 어느 쪽이 화면을 만들고 갱신하며 해제하는지 추적한다. |
| [사진 선택 도구](https://developer.android.com/training/data-storage/shared/photo-picker)는 사용자가 선택한 사진과 영상에 대한 접근을 허용한다. | P09 사진 일기에서 선택과 취소를 비교한다. 앱을 다시 열었을 때 어제 고른 사진을 계속 읽을 수 있는지도 확인한다. |
| [Media3 시작하기](https://developer.android.com/media/media3/exoplayer/hello-world)는 플레이어 생성을, [백그라운드 재생](https://developer.android.com/media/media3/session/background-playback)은 서비스가 플레이어와 미디어 세션을 관리하는 방법을 설명한다. | P10 음악과 P11 동영상에서 홈으로 이동하고 시스템 재생 버튼을 눌러 본다. 먼저 각 앱의 기대 동작을 정하고 실제 재생 여부와 자원 해제 시점을 대조한다. |
| [NDK 입문](https://developer.android.com/ndk/guides)은 C/C++ 라이브러리를 앱에 포함하고 JNI로 호출하는 과정을 설명한다. | 선택 실습으로 P02 계산기의 연산 하나를 Kotlin과 C++에서 각각 호출한다. 같은 입력으로 결과를 비교하고 네이티브 라이브러리 로드 실패를 연산 오류와 구분한다. |

## 테스트와 촬영에서 남길 증거

| 공식 자료에서 확인한 내용 | 교재에서 직접 해 볼 일 |
|---|---|
| [Android 테스트 기초](https://developer.android.com/training/testing/fundamentals)는 개발 머신의 로컬 테스트와 기기 또는 에뮬레이터에서 실행하는 계측 테스트를 구분한다. | P02에서는 계산 결과를 로컬에서 검사하고 버튼 입력과 표시는 계측 테스트로 확인한다. P12 AI 채팅은 가상 서버의 지연과 오류를 재현하고 실제 서비스 연결 여부를 별도로 표시한다. |
| [Macrobenchmark 안내](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)는 배포 환경에 가까운 디버깅 불가 빌드를 측정 대상으로 권한다. | P13 학습 앱에서 시작과 목록 스크롤을 따로 측정한다. 기기, 빌드 유형, 반복 조건, 측정값을 남기고 시연 영상은 동작 확인에 쓴다. |
| [Android Studio 기기 녹화](https://developer.android.com/studio/debug/am-video)는 Logcat에서 탭을 표시하고 최대 3분의 무음 MP4를 저장할 수 있다. 에뮬레이터 자체 녹화는 WebM과 GIF를 지원한다. | 프로젝트 생성과 중단점 설정은 Mac의 IDE 화면을 녹화한다. 기기 영상은 탭과 화면 전환에 쓴다. 각 단계 끝에는 독자가 멈춰 비교할 스크린샷을 둔다. |

## 예제용 기준표

| 항목 | 2026-12-17 확인값 | 제작할 때 기록할 값 |
|---|---|---|
| Android Studio | [공식 안정판 안내](https://developer.android.com/studio/releases)는 Rabbit 3 2026.2.3, 이 Mac 설치본의 `Info.plist`는 2026.1 | 실제 촬영한 버전과 빌드 번호, 템플릿 이름, 메뉴 경로 |
| Android SDK | 설치된 플랫폼 중 Android 17의 API 수준은 37.0 | 프로젝트의 `minSdk`, `compileSdk`, `targetSdk`와 실행 기기의 API 수준을 각각 기록 |
| Kotlin과 Compose | 첫 앱 Codelab은 `Empty Activity`와 최소 API 24를 예로 사용 | 생성한 프로젝트의 Kotlin, Compose BOM 사용 여부와 버전, AGP, Gradle Wrapper, Gradle JDK |
| Media3 | 공식 시작 예제의 `media3-exoplayer`는 1.11.1 | P10과 P11에서 실제로 해석된 모듈별 버전과 재생한 미디어 형식 |
| NDK | 설치본 중 r28c의 패키지 버전은 28.2.13676358 | 선택 실습에 사용한 `ndkVersion`, CMake 버전, 기기 ABI |

설치 정보는 앱과 SDK의 메타데이터에서 읽었다. 이 단계에서는 샘플을 빌드하거나 기기에서 실행하지 않았다. 제작 시 같은 소스에서 빌드와 실행을 확인한 조합을 해당 실습의 재현 기준으로 남긴다.
