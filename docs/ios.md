<!-- Author: JunyoungJung · Created: 2026-12-17 -->

# iOS 경험으로 Android의 동작 예측하기

[전체 지도](paths.md) · [프로젝트 요구사항](projects.md) · [비교 질문의 근거](research/community.md)

왼쪽의 iOS 경험으로 결과를 한 줄 적고, 오른쪽 Android 실습을 실행한 다음 틀린 예측에 표시한다. 서로 다른 플랫폼에서 같은 기능을 구현해도 객체의 책임과 수명은 달라질 수 있다. 아래 비교는 실습 설계이며 구현·실측 결과는 제작 단계에서 채택한 환경과 함께 남긴다.

## 어떤 앱을 몇 번 만들까?

기본 구현은 모두 Kotlin + Compose다. 아래는 추가로 제작하거나 읽을 비교 범위다. 초회에는 기본 구현을 마치고 비교판은 관련 지식 교재를 읽은 뒤 연다.

| 프로젝트 | 비교 구현 범위 | 동일하게 맞출 조건 |
|---|---|---|
| P02 계산기 | **전체 앱 5종** · UIKit, SwiftUI, Java + XML, Kotlin + XML, Kotlin + Compose | 키 입력표와 오류 복구. Java와 Kotlin은 같은 XML로 언어 차이를 먼저 확인하고, Kotlin의 UI 도구만 바꿔 한 번 더 본다. |
| P04 할 일 | **전체 앱 3종** · SwiftUI, Kotlin + XML, Kotlin + Compose | 같은 두 항목과 완료·필터 순서. 화면 이동 후 선택 상태와 저장 결과를 비교한다. |
| P07 도서 검색 | SwiftUI와 Compose 검색 화면, Android의 RxJava·코루틴 요청 처리 비교 | 같은 응답 파일과 지연 순서. UI와 비동기 도구를 한꺼번에 바꾸지 않는다. |
| P09 사진 일기 | UIKit, Android Custom View, Compose Canvas의 **드로잉 화면만** | 같은 사진·획 좌표·되돌리기 입력. 사진 선택과 저장은 Android 본편에서 다룬다. |
| P11 동영상 | AVPlayer와 Media3로 **같은 영상 제어 장면** 구현 | 재생·정지·탐색 시점과 미디어 파일. PiP 지원 여부와 기기 차이를 따로 표기한다. |
| P12 AI 채팅 | [TutorAtlas의 Swift·View 구현](research/code.md) 읽기와 새 Compose 구현 | 같은 가상 서버의 턴·순번·중지 사건을 대조한다. |

P00·P01·P03·P05·P06·P08·P10·P13은 Android 앱 하나에 iOS 비교 설명을 붙인다. P02의 C++ 호출과 P09의 Rust 연동은 기본 앱 안에서 따로 여는 심화 실험이다.

## 프로젝트별 비교 질문

| 실습 | 익숙한 iOS 개념 | Android에서 살펴볼 대상 | 예측과 확인 | 관련 장 |
|---|---|---|---|---|
| <a id="p00"></a>[P00 Hello Android](projects.md#p00) | Xcode의 실행 대상과 Preview | Studio의 Run 구성·AVD·Compose Preview | 어떤 모듈을 어느 기기에 설치했는지, 미리보기와 설치 앱이 서로 다른 문구를 보여 주는 이유를 찾는다. | [V02.3](volumes.md#v02-3) · [V16.1](volumes.md#v16-1) |
| <a id="p01"></a>[P01 프로필 카드](projects.md#p01) | SwiftUI의 modifier와 UIKit 레이아웃 | Compose Modifier와 리소스 | 여백과 배경을 적용하는 순서를 바꾸고 큰 글자에서 실제 터치 영역을 확인한다. | [V08.1](volumes.md#v08-1) · [V06.5](volumes.md#v06-5) |
| <a id="p02"></a>[P02 계산기](projects.md#p02) | SwiftUI @State와 UIKit 버튼 액션 | remember·rememberSaveable과 View 리스너 | 같은 숫자를 두 번 누르고 화면을 다시 만든다. 재구성·Activity 재생성·프로세스 복원을 따로 기록한다. | [V08.2](volumes.md#v08-2) · [V06.2](volumes.md#v06-2) |
| <a id="p03"></a>[P03 단위 변환기](projects.md#p03) | Optional과 guard let | 널 허용 타입과 안전한 숫자 변환 | 입력이 비었을 때와 0일 때 같은 결과를 내는 기본값 처리를 찾아 고친다. | [V03.2](volumes.md#v03-2) · [V18.1](volumes.md#v18-1) |
| <a id="p04"></a>[P04 할 일](projects.md#p04) | @Binding·List와 화면 이동 | 값과 콜백·LazyColumn·RecyclerView·Navigation | 행의 완료 요청을 부모가 거절할 때 체크 표시와 남은 개수가 함께 유지되는가? 식별자와 목록 위치를 구분한다. | [V08.3](volumes.md#v08-3) · [V07.4](volumes.md#v07-4) |
| <a id="p05"></a>[P05 메모장](projects.md#p05) | Swift struct·배열과 참조형 프로퍼티 | data class와 중첩된 가변 컬렉션 | 대입, copy(), 내부 목록 복사 세 경우에 편집 취소 후 원본을 비교한다. Swift 쪽에도 참조형 요소를 넣어 본다. | [V03.4](volumes.md#v03-4) · [V11.5](volumes.md#v11-5) |
| <a id="p06"></a>[P06 가계부](projects.md#p06) | SwiftData·Core Data의 저장 단위 | Room의 DAO와 트랜잭션 | 두 잔액 중 한쪽 저장만 실패하게 만들고, 화면의 임시 합계와 재조회한 값을 비교한다. | [V11.3](volumes.md#v11-3) · [V11.4](volumes.md#v11-4) |
| <a id="p07"></a>[P07 도서 검색](projects.md#p07) | URLSession·Task·AsyncSequence | OkHttp·Retrofit·코루틴과 Flow | 취소를 요청한 시점과 이전 응답이 화면에서 제외된 시점을 표시한다. 최신 요청만 표시하려면 무엇을 검사해야 하는가? | [V09.2](volumes.md#v09-2) · [V10.3](volumes.md#v10-3) |
| <a id="p08"></a>[P08 날씨](projects.md#p08) | Core Location·BackgroundTasks | 위치 권한과 WorkManager | 정확한 시각에 결과가 온다고 가정하지 않고 권한 거부, 지연, 마지막 성공 시각을 표현한다. | [V14.1](volumes.md#v14-1) · [V14.4](volumes.md#v14-4) |
| <a id="p09"></a>[P09 사진 일기](projects.md#p09) | PhotosPicker·UIView 드로잉 | 사진 선택 도구·Custom View·Compose Canvas | 사진을 그린 사각형의 원점과 배율을 기록한다. 화면 좌표를 그대로 저장한 경우와 사진 기준 좌표를 비교한다. | [V12.1](volumes.md#v12-1) · [V12.2](volumes.md#v12-2) |
| <a id="p10"></a>[P10 음악 플레이어](projects.md#p10) | AVAudioSession·재생 명령 처리 | 오디오 포커스·MediaSession·서비스 | 화면이 사라질 때 누가 재생을 유지하며 시스템 일시정지는 어느 경로로 화면에 전달되는가? | [V13.3](volumes.md#v13-3) · [V14.3](volumes.md#v14-3) |
| <a id="p11"></a>[P11 동영상 플레이어](projects.md#p11) | AVPlayer·AVPlayerLayer와 PiP | ExoPlayer·Surface와 PiP | 영상 출력 대상 교체와 재생기 재생성을 구분한다. 위치를 요청한 시각과 실제 표시 프레임을 따로 관찰한다. | [V12.5](volumes.md#v12-5) · [V13.4](volumes.md#v13-4) |
| <a id="p12"></a>[P12 AI 채팅](projects.md#p12) | URLSession.AsyncBytes·Task 취소 | 스트림 수집·Job 취소와 서버 중지 | 클라이언트가 읽기를 멈춘 경우와 서버가 중지를 확인한 경우를 이벤트로 구별한다. | [V09.4](volumes.md#v09-4) · [V10.5](volumes.md#v10-5) |
| <a id="p13"></a>[P13 학습 앱](projects.md#p13) | Swift Package·XCTest·Instruments·TestFlight | Gradle 모듈·기기 검사·Profiler·Play 내부 테스트 | 같은 장애에 대해 로컬 테스트가 보장하는 범위와 설치 앱에서만 확인한 동작을 나눠 보고한다. | [V15.5](volumes.md#v15-5) · [V18.5](volumes.md#v18-5) · [V19.5](volumes.md#v19-5) · [V20.4](volumes.md#v20-4) |

## 독립 과제에서 사용할 기록 예시

**P04 · 완료 요청을 부모가 거절하는 경우**에 두 항목 중 첫 행을 탭한다. 부모가 아직 변경을 승인하지 않은 동안 첫 행의 표시와 미완료 개수를 예측한다. 변경 요청을 한 번 거절하고 한 번 승인한다. 각 시점에 행이 받은 값, 부모의 목록, 요약 숫자를 기록한다. 둘이 어긋나면 처음 값이 달라진 단계로 돌아가 누가 무엇을 바꿨는지 설명한다. [상태 끌어올리기](https://developer.android.com/develop/ui/compose/state?hl=ko)와 [P04 요구사항](projects.md#p04)을 함께 읽는다.
