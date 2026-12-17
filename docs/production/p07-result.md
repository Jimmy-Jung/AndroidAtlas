<!-- Author: JunyoungJung · Created: 2026-12-17 -->

# P07 도서 검색 · 실행과 촬영 기록

[촬영 계획](../../production/p07.toml) · [검수 파일](../../production/p07-release.json) · [시작 코드](../../book/practice/p07/starter/) · [완성 코드](../../book/practice/p07/solution/)

## 검색어를 바꾸지 않았는데 제목이 달라지는가

2026년 12월 17일에 Android 에뮬레이터에서 시작 앱, 1단계와 2단계의 debug APK를 각각 설치하고 실행했다. 시작 앱에서는 검색을 누르면 ‘고른 검색어 · Kotlin’이 표시됐다. 1단계에서는 요청 #1에 ‘코틀린 산책 · 초판’, 요청 #2에 ‘코틀린 산책 · 개정판’이 보였다. 로컬 서버에도 두 요청과 응답이 남았다. [첫 검색](../../book/assets/p07-first.jpg)과 [두 번째 검색](../../book/assets/p07-revised.jpg)을 비교할 수 있다.

2단계는 앱과 서버를 모두 다시 시작했다. 앱에서 한 번에 한 요청만 보내고 응답을 확인한 뒤 다음 검색어를 선택했다.

| 앱 번호 | 검색어 | 서버 관찰 | 화면 관찰 |
|---|---|---|---|
| 1 | Kotlin | 200, 배열 원소 두 개 | 초판과 함께 읽는 코루틴 |
| 2 | empty | 200, 빈 배열 | 결과가 없어 다른 검색어 안내 |
| 3 | drop | 응답 전 연결 종료 | 통신 실패, 서버 연결 확인 안내 |
| 4 | error | 503, 점검 중 | 서버 오류, HTTP 503 |
| 5 | Kotlin | 같은 검색어 두 번째 응답 | 개정판과 함께 읽는 코루틴 |

첫 촬영에서는 #2가 앱에서 통신 실패였고 서버에는 요청이 없었다. 단일 응답 후 연결을 닫는 Python 서버가 `Connection: close`를 명시하도록 고치고 응답 헤더 검사도 추가했다. 재촬영 때는 1단계 두 건과 2단계 다섯 건 모두 화면과 서버가 일치했다. 첫 촬영은 교재에 싣지 않았다.

## 재현 환경과 검증 범위

- Python 3.14.4의 [ThreadingHTTPServer](https://docs.python.org/3/library/http.server.html)로 호스트 127.0.0.1의 18075 포트에서 응답했다. 앱은 [Android 에뮬레이터의 호스트 주소](https://developer.android.com/studio/run/emulator-networking-address) 10.0.2.2에 접근했다. [HTTP 허용 설정](https://developer.android.com/privacy-and-security/security-config)은 debug의 해당 주소에 한정했다.
- AtlasPhone, Android 36.1 이미지, arm64-v8a, 1080 × 2400. BookSearch의 앱 ID는 `org.androidatlas.books`다. JBR 21.0.10, Gradle 9.5.0, AGP 9.3.3, Kotlin Compose 플러그인 2.2.10, compile SDK 36.1, target 36, min 24, Retrofit 및 Gson 변환기 2.11.0, OkHttp 4.12.0을 사용했다.
- Python HTTP 테스트 4건과 JVM 테스트 5건이 통과했다. JVM에서 로컬 HTTP 요청의 검색어와 번호, 제목 순서, 빈 결과, 잘못된 본문과 503을 확인했다. 연결 예외는 JVM에서는 대역으로, 에뮬레이터에서는 서버가 실제로 연결을 끊어 확인했다.
- APK는 외장 작업 사본에서 Gradle로 빌드하고 adb로 설치했다. Studio의 Debug 버튼과 중단점, 실물 휴대전화, iOS 동작은 이 기록의 검증 대상에 포함하지 않았다.
- 배포용 ZIP 두 개의 파일과 작업 소스를 바이트 단위로 비교했다. 시작 ZIP을 푼 뒤 출판된 본문의 코드 블록으로 1단계 및 2단계의 Kotlin 파일을 다시 구성해 촬영한 앱의 소스와 일치함을 확인하고 2단계 재구성본을 빌드했다.
- 에뮬레이터 화면의 상단을 잘라 사진 6장을 만들었다. 화면 녹화 두 편은 위쪽 1080 × 1500을 720 × 1000으로 줄이고 마지막 프레임을 유지했다. 별도 소리나 IDE 화면은 없다. 에이전트가 Chrome에서 1280픽셀 너비로 1단계, 390픽셀 너비로 2단계를 열어 재생과 정지, 한국어 자막 4개와 9개의 로드 및 첫 자막 표시를 확인했다. V10.1, V10.2와 V09.3 본문 링크로 이동해 각각 원래 단계로 돌아왔다.

## 취소 뒤의 응답과 재시도

2026년 12월 17일 같은 AtlasPhone에서 3단계 APK를 새로 실행했다. [사용자 취소](../../book/assets/p07-cancel.jpg)와 [통신 실패](../../book/assets/p07-offline.jpg)는 다른 안내를 표시했다.

| 앱 조작 | 로컬 서버 기록 | 화면에서 확인한 내용 |
|---|---|---|
| #1 A를 요청하고 대기 중 취소 | A 접수 후 3,000ms를 기다려 200과 ‘Android 첫걸음’을 썼다. | 사용자 취소 안내가 남았다. 서버가 쓴 응답이 앱까지 전송됐는지는 이 기록으로 알 수 없다. |
| 서버 종료 후 #2 B 검색 | 접수 기록이 없다. | 통신 실패와 B 재시도 버튼이 나타났다. |
| 입력란만 Kotlin으로 변경하고 서버 재시작 후 B 재시도 | #3 B를 받아 300ms 뒤 200을 보냈다. | [입력란은 Kotlin, 결과는 B의 반응형 UI](../../book/assets/p07-restored.jpg)였다. |

실제 서버가 이전 작업을 멈췄다는 판단은 하지 않았다. JVM에서는 응답을 기다리는 대역이 취소 후 종료됐는지, 통신 실패 뒤 재시도를 두 번 불러도 새 호출은 한 건인지 검사했다. [Retrofit 2.11.0의 취소 전달](https://github.com/square/retrofit/blob/2.11.0/retrofit/src/main/java/retrofit2/KotlinExtensions.kt)과 [코루틴 테스트 1.10.2의 가상 시간](https://github.com/Kotlin/kotlinx.coroutines/blob/1.10.2/kotlinx-coroutines-test/README.md)을 대조했다.

## 최신 요청과 마지막 응답이 어긋난 두 경우

4단계 APK에서 A와 B를 차례로 보냈다. 서버에는 3,000ms 지연의 A와 300ms 지연의 B가 접수됐다. 응답은 B, A 순이었다. [B가 도착한 시점](../../book/assets/p07-fast.jpg)과 [A까지 도착한 시점](../../book/assets/p07-late.jpg) 모두 B의 ‘반응형 UI’ 한 권만 보였다. 두 번째 화면에 ‘응답 #1 제외’가 추가됐다.

첫 독립 과제 촬영은 앱 시작 직후 Kotlin을 연달아 눌렀다. 서버가 #2를 먼저 접수해 초판을 배정하고 #1에 개정판을 배정했다. 앱이 최신 요청 #2를 유지해도 초판이 남았으므로 원하는 지연 조건을 재현하지 못했다. 이 영상은 배포에서 제외했다. 4단계 완성 코드에서만 초판 지연을 950ms에서 3,000ms로 바꾸고 서버와 앱을 재시작했다. #1 접수를 확인한 뒤 0.8초를 기다리고 두 번째 검색을 눌렀다.

| 관찰 순서 | 서버 | 앱의 최근 기록 |
|---|---|---|
| 1 | #1 Kotlin 첫 접수, 3,000ms | 요청 #1 Kotlin |
| 2 | #2 Kotlin 둘째 접수, 450ms | 요청 #2 Kotlin |
| 3 | #2 개정판과 함께 읽는 코루틴, 200 | 응답 #2 표시 |
| 4 | #1 초판과 함께 읽는 코루틴, 200 | 응답 #1 제외 |

[최종 화면](../../book/assets/p07-same.jpg)에는 #2와 개정판이 남았다. 이 순서는 서버와 앱 양쪽 기록에서 확인했다. 가상 시간이 흐르는 JVM 검사만으로 HTTP 도착 순서를 판정하지 않았다.

## 3·4단계 재구성과 자료 확인

- macOS에서 출판 함수가 생성한 시작 ZIP을 외장 작업 폴더에 풀었다. 2단계의 세 파일과 3단계 출판 본문의 코드 및 테스트 의존성을 적용한 뒤 4단계 코드와 수동 변경 두 곳을 차례로 적용했다. 두 단계 모두 debug APK 빌드와 JVM 검사에 성공했다. 4단계의 앱 Kotlin 파일, 테스트 추가분, 앱 Gradle 설정, 응답 JSON이 완성 코드와 일치했다.
- 4단계 완성 코드에서 기존 JVM 5건과 요청 제어 4건, Python 서버 4건이 통과했다. 재구성본에서 번호와 대기 여부를 검사하던 조건을 검색어 비교만으로 바꿨을 때 같은 검색어 검사에서 개정판 대신 초판이 나와 실패했다. 원래 조건을 복구한 뒤 요청 제어 4건이 다시 통과했다.
- 배포용 사진 6장과 무음 영상 3편은 에뮬레이터 화면에서 상단 영역을 사용했다. 720 × 1200 영상은 14초, 11초, 9초다. 원본 프레임과 한글 자막 구간을 대조하고 끝 화면을 잠시 유지했다. Studio 중단점, 실기기, iOS, 브라우저 조작은 이 두 단계의 검사 범위에서 제외했다.

## 5단계 · 세 구현이 마지막에 표시한 판본

2026년 12월 17일 macOS에서 같은 `server/books.py`와 완성본 `server/responses.json`을 사용했다. 각 구현에 앞서 서버를 재시작했다. Android는 같은 AtlasPhone에서 `MainActivity`의 `viewModels` 타입만 바꾼 debug APK 두 개를 설치했다. RxJava 3.1.11, RxAndroid 3.0.2, Retrofit RxJava 3 어댑터 2.11.0을 추가했다. SwiftUI는 Xcode 27.2(27B52), iPhone 17 시뮬레이터, iOS 27.2에서 검사했다.

| 서버에서 확인한 순서 | 화면과 자동 검사에서 확인한 내용 |
|---|---|
| Kotlin #1 접수(3000ms), #2 접수(450ms), #2 응답, #1 응답 | [코루틴](../../book/assets/p07-coroutine.jpg), [SwiftUI](../../book/assets/p07-swift.jpg), [RxJava](../../book/assets/p07-rx.jpg) 모두 ‘응답 #2 표시’와 ‘응답 #1 제외’를 기록했다. ‘코틀린 산책 · 개정판’과 ‘함께 읽는 코루틴’이 남았다. |
| Android에서 #3 A 접수 후 취소, 입력을 B로 바꾸고 #4 A 요청 | 두 구현 모두 ‘취소 #3’ 뒤 [요청 #4 · A와 Android 첫걸음](../../book/assets/p07-rx-retry.jpg)을 표시했다. 서버에는 #3의 응답 기록도 남았다. |
| Android에서 #5 A 접수, #6 B 접수, #6 B 응답, #5 A 응답 | 두 구현 모두 ‘응답 #6 표시’, ‘응답 #5 제외’가 남았고 ‘반응형 UI’를 유지했다. 코루틴 첫 회차에서 두 요청이 통신 실패로 표시돼 그 회차는 제외했다. 서버를 다시 시작하고 두 응답을 모두 확인한 뒤 재촬영했다. |
| SwiftUI에서 취소와 재시도, A·B 순서 역전 | XCUITest는 판본 검사와 별개로 앱을 열어 #1 A 취소 후 #2 A 재시도, #4 B 표시 후 #3 A 제외를 검사했다. 단독 실행이라 본문에 이어서 누를 때보다 번호가 2씩 작다. |

SwiftUI의 UI 검사 두 건이 통과했다. 실행 전 서버에서 Kotlin을 먼저 검색하면 판본이 바뀌므로 `python3 server/books.py`를 새로 실행하고 Xcode에서 BookSearch 스킴으로 Product → Test를 실행한다. 실제 기기와 Studio 중단점 조작은 검증하지 않았다.

### 내려받은 자료와 원고 대조

- 로컬 출판 주소에서 시작 ZIP 39개 파일과 완성 ZIP 62개 파일을 내려받고 압축을 풀어 각 파일의 SHA-256을 검수 목록과 대조했다. 두 프로젝트 모두 Gradle로 debug APK를 빌드했다. 시작 앱에는 JVM 검사가 없고 완성 앱에서는 요청 제어 4건, 응답 처리 5건, RxJava 3건이 통과했다. SwiftUI 프로젝트도 완성 ZIP에서 `build-for-testing`에 성공했다.
- 시작 ZIP에 4단계의 인용 원본과 테스트 의존성을 적용했다. 4단계 당시 `Catalog.kt`와 `MainActivity.kt`는 각각 `checkpoints/p07-2`와 `checkpoints/p07-4`에 보존했다. 4단계의 `app/build.gradle.kts`는 시작본의 JUnit 의존성 바로 아래에 코루틴 테스트 의존성 한 줄을 추가하면 복원된다. SHA-256은 `21e03565759ddd0ae34ffbaa3c5d357122f078bf26f9c2899f82f82918f652ba`다.
- 원고에서 인용한 5단계 변경을 이어서 적용해 완성본의 앱 Kotlin 파일, 두 요청 검사 파일, 앱 빌드 설정, 서버 응답 파일과 바이트 단위로 대조했다. 복원한 프로젝트도 debug APK 빌드와 JVM 검사 7건을 통과했다. 완성본의 응답 처리 검사 5건은 이 복원 절차에 포함하지 않았다.
- 내려받은 완성 ZIP과 시작 ZIP에서 복원한 앱을 에뮬레이터에 각각 설치하고 독립 과제를 다시 실행했다. 서버를 매번 초기화하고 첫 요청 접수 후 0.82초를 기다린 다음 두 번째 검색을 눌렀다. 두 앱 모두 개정판과 ‘응답 #2 표시’, ‘응답 #1 제외’가 남았다. 상태 표시줄을 제외한 화면 상단의 같은 영역(가로 1080px, 세로 1600px, 위에서 160px 아래)의 픽셀 해시도 일치했다.

### 중단점과 기록 대조

완성본에서 코루틴 검사 한 건을 골라 다음 명령으로 멈췄다.

```sh
./gradlew :app:testDebugUnitTest --tests '*RequestsTest.lateAIsDeliveredButDoesNotReplaceB' --debug-jvm --rerun
```

다른 터미널에서 `jdb -attach localhost:5005`로 연결하고 아래 두 중단점을 설정한 뒤 `cont`를 입력했다.

```text
stop at org.androidatlas.books.SearchModel:32
stop at org.androidatlas.books.RequestsTest$lateAIsDeliveredButDoesNotReplaceB$1:75
```

첫 두 번은 `print query`, `print id`로 읽고 각각 `cont`로 진행했다. 마지막에는 `print arrivals.toString()`, `print model.getState().getValue().getEvents().toString()`, `print model.getState().getValue().getQuery()`를 사용했다. 마지막 `cont` 뒤 검사가 통과했다.

| JVM 검사에서 멈춘 지점 | JDB 출력 | 별도로 실행한 4단계 에뮬레이터와 HTTP 서버 |
|---|---|---|
| submit 첫 호출 | A, 1 | #1 A 접수, 3,000ms 지연 |
| submit 두 번째 호출 | B, 2 | #2 B 접수, 300ms 지연 |
| 가상 시계 진행 후 | [2, 1], 요청 #1 A, 요청 #2 B, 응답 #2 표시, 응답 #1 제외, 최종 검색어 B | #2 B 응답 뒤 #1 A 응답, [B의 제목 유지](../../book/assets/p07-late.jpg) |

[JDB 영상](../../media/p07-debug.mp4)은 서버를 사용하지 않는 가상 시간 검사다. JDB 원본 로그에서 스레드 프롬프트를 덜어 내고 중단 위치와 출력값을 Chrome에 표시해 캡처했다. 세 장면을 4초, 4초, 8초씩 보여 준다. 1152 × 810 무음 영상이며 [한국어 자막](../../media/p07-debug.vtt)을 붙였다. Studio 디버거 화면은 촬영하지 않았다.

### 전체 영상과 복귀 링크

[5단계 영상](../../media/p07-rx-search.mp4)은 720 × 1200, 무음 24초다. RxJava에서 요청 1~6의 화면을 녹화하고 상단을 잘라 마지막 장면을 잠시 유지했다. [한국어 자막](../../media/p07-rx-search.vtt)과 화면 전환을 대조했다.

| 시작 | 실습 | 영상 길이 |
|---|---|---|
| 0:00 | [초판과 개정판](../../book/content/01-실습/08-도서%20검색/01-같은%20검색어로%20초판과%20개정판%20읽기.md) | 8초 |
| 0:08 | [빈 목록과 연결 실패](../../book/content/01-실습/08-도서%20검색/02-빈%20목록과%20연결%20실패%20구별하기.md) | 19초 |
| 0:27 | [취소와 재시도](../../book/content/01-실습/08-도서%20검색/03-취소와%20재시도.md) | 14초 |
| 0:41 | [순서 역전](../../book/content/01-실습/08-도서%20검색/04-순서%20역전.md) | 11초와 9초 |
| 1:01 | [SwiftUI와 RxJava 비교](../../book/content/01-실습/08-도서%20검색/05-같은%20검색을%20SwiftUI와%20RxJava로%20대조하기.md) | 24초와 16초 |

로컬 사이트의 Chrome에서 다섯 시각과 각 실습 주소를 대조했다. 4단계 시간표를 눌러 두 장면과 5단계로 이어질 때 재생과 VTT 교체를 확인했다. 1:25에 RxJava에서 JDB 장면으로 넘어갈 때도 재생과 새 자막을 확인했다. 전체 영상을 접으면 재생이 멈췄고 5단계 실습 링크가 해당 본문을 열었다. 너비 1280px과 390px에서 본문의 V09.5 링크를 따라갔다가 P07 5단계로 돌아왔다.
