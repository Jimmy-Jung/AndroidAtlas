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
