<!-- Author: JunyoungJung · Created: 2026-12-17 -->

# P11 동영상 플레이어 · 실행과 촬영 기록

[실습 시작](http://127.0.0.1:8786/#book/p11-1) · [촬영 계획](../../production/p11.toml) · [검수 파일](../../production/p11-release.json) · [시작 코드](../../book/practice/p11/starter/) · [완성 코드](../../book/practice/p11/solution/)

## 선택한 파일과 표시한 프레임

[시작 자료](../../book/practice/p11/starter/MEDIA.md)는 직접 만든 H.264 무음 영상 두 편과 한국어 WebVTT 두 개다. 각 MP4를 FFmpeg로 검사해 120초 길이를 확인하고 30초의 프레임을 추출했다. ID와 시계는 영상 픽셀에 들어 있다. 영상마다 10초 구간 12개의 자막을 별도 파일로 읽는다.

| 판본과 조작 | 화면에서 읽은 값 | 근거 |
|---|---|---|
| 시작본 실행 | 선택 A와 a.mp4, a.vtt 경로 | 에뮬레이터 캡처 |
| 1단계 A → B → A | 남색 A 00:00, 자주색 B 00:00, 다시 남색 A 00:00 | [선택 녹화](../../media/p11-switch.mp4) |
| 2단계 A 재생 후 일시정지 | 00:03에서 정지, 구간 자막은 A · 0초 · 파도 | [탐색 녹화](../../media/p11-seek.mp4) |
| A에서 30초 이동 | A 00:30, A · 30초 · 파도, 일시정지 상태 | [A의 정지 화면](../../book/assets/p11-a30.jpg) |
| B로 교체 | B 00:00, B · 0초 · 노을, 일시정지 상태 | [B의 첫 장면](../../book/assets/p11-b0.jpg) |
| B에서 30초 이동 | B 00:30과 B · 30초 · 노을이 녹화 끝까지 유지 | [탐색 녹화 후반부](../../media/p11-seek.mp4) |

표의 교체 결과는 새 항목의 첫 장면을 출력한 뒤 읽었다. 버퍼링이 끝나는 정확한 시각이나 프레임 단위의 출력 지연을 측정하지 않았다. 앱 화면을 중심으로 잘라 사진 세 장과 영상 두 편을 만들었다. 첫 영상은 마지막 화면을 2초 연장했다. 각 녹화의 조작 설명은 별도의 한국어 WebVTT로 제공한다.

## 테스트와 본문 재현

- [1단계 코드](../../book/practice/p11/solution/steps/01/)의 기기 테스트 한 건으로 MediaItem에 들어간 두 MP4 경로를 확인했다. [2단계 코드](../../book/practice/p11/solution/steps/02/)에는 기기에서 버튼과 자막을 검사하는 Compose 테스트도 포함했다.
- API 36.1에서 Espresso 3.5.1이 입력 관리자를 찾지 못해 테스트 의존성을 Espresso 3.7.0과 AndroidX Test JUnit 1.3.0으로 맞췄다. 1단계에 두 번째 검사를 붙이면 첫 파도 자막을 기다리다 실패했다. 2단계에서는 두 검사 모두 통과했다. 프레임 안의 시계와 배경색은 별도로 캡처와 녹화에서 대조했다.
- 로컬 출판 결과의 ZIP 두 개를 프로젝트별로 원본과 바이트 단위로 대조했다. 시작 ZIP에 컴파일한 본문에서 추출한 코드를 차례로 반영해 1·2단계 소스와 비교하고 2단계를 다시 빌드했다. 재구성한 APK, 촬영에 사용한 2단계 APK와 기기에서 읽은 설치본의 SHA-256은 모두 `20107c41144ec9b19ba7f67e6fb795bd52562ead9bc5a2952b8bb9bb3551076f`였다.

## 실행 환경과 확인 범위

빌드와 설치에는 Gradle Wrapper 9.5.0과 adb를 사용했다. Android Studio의 JBR 21.0.10, AGP 9.3.3, Kotlin Compose 플러그인 2.2.10, Compose BOM 2026.02.01, Media3 ExoPlayer와 UI 1.11.1을 사용했다. compile SDK 36.1, target SDK 36, min SDK 24이며 앱 ID는 `org.androidatlas.video`, 변형은 debug다. AtlasPhone 에뮬레이터 API 36.1, 1080 × 2400에서 실행했다.

1·2단계에서는 로컬 영상을 바꿀 때마다 첫 위치에서 연다. 이 기록의 대상은 선택, 일시정지, 탐색과 자막 교체다. 실기기, 독립 학습자의 재현, 브라우저에서의 다운로드와 IDE 조작은 이 검증에 포함하지 않았다. [Media3의 자막 설정](https://developer.android.com/media/media3/exoplayer/media-items), [상태와 탐색 알림](https://developer.android.com/media/media3/exoplayer/listening-to-player-events), [영상 출력 표면](https://developer.android.com/media/media3/ui/surface)을 원고와 대조했다.

## 3–5단계 · 화면 전환과 위치 기록

같은 AtlasPhone 휴대전화 에뮬레이터(`sdk_gphone64_arm64`, API 36.1, 1080 × 2400)에서 단계별 debug 앱을 설치했다. Android의 PiP 기능 조회 결과는 true였고 실제 진입 후 작업의 창 모드가 `pinned`로 바뀌었다. 기능을 제공하지 않는 기기나 권한을 거부한 경우의 화면은 검사하지 않았다.

| 조작 | 관찰 | 근거 |
|---|---|---|
| A 일시정지 상태로 30초 이동 후 가로 회전 | 00:30과 ‘A · 30초 · 파도’, 일시정지 상태가 그대로 보였다. | [가로 화면](../../book/assets/p11-rotate.jpg) |
| 세로 복귀 후 재생, 화면 속 화면 선택 | 전환 직후 잠시 앱 아이콘이 보인 뒤 작은 창에서 00:37, 00:38, 00:39가 보였다. | [작은 창](../../book/assets/p11-pip.jpg) |
| 앱을 다시 전면으로 가져오기 | A 00:43과 ‘A · 40초 · 파도’, 재생 중이 보였다. 실행 직전부터 이 구간을 포함한 ExoPlayerImpl 로그에서 Init 한 건을 읽었다. | [회전과 PiP, 홈 이동 녹화](../../media/p11-window.mp4) |
| 재생 중 일반 홈 이동 후 복귀 | 작은 창 없이 홈이 보였다. 앱에 돌아와 A가 00:45에서 멈춘 것을 확인했다. | [복귀 후](../../book/assets/p11-home.jpg) |
| A 30초에서 B로 전환 후 다시 A 선택 | [B 00:00 노을](../../book/assets/p11-first-b.jpg)과 [A 00:30 파도](../../book/assets/p11-back-a.jpg)를 읽었다. 홈 이동 뒤 강제 종료하고 새로 실행해도 A 00:30이 보였다. | [두 영상의 위치 복원](../../media/p11-restore.mp4) |
| 첫 요청을 그대로 둠 | 버퍼링 중 재생 요청 → 재생 중 → 사용자가 일시정지한 00:02로 바뀌었다. | [전송 대기](../../book/assets/p11-wait.jpg) |
| 로컬로 복귀한 뒤 다시 요청하고 도중에 일시정지 | [버퍼링 중 일시정지 요청](../../book/assets/p11-hold.jpg) 뒤 [일시정지 상태](../../book/assets/p11-still.jpg)로 바뀌고 00:02가 유지됐다. | [두 요청 녹화](../../media/p11-buffer.mp4) |

[실습 서버](../../book/practice/p11/starter/delay.py)를 Mac의 루프백 주소에서 실행했다. adb reverse로 기기와 18116번 포트를 연결하고 본문 전송을 5초 늦췄다. 서버에서 A에 대한 GET 200 두 건을 확인했다. 별도로 완성 ZIP의 서버에서 지연을 0초로 지정해 A와 B의 응답 본문이 각 MP4와 바이트 단위로 일치하고 목록 밖의 경로가 404임을 확인했다. 초기 준비 지연만 관찰했으며 디코더 버퍼 잔량과 재생 중 네트워크 중단은 측정하지 않았다.

### 실패에서 통과까지

- [3단계](../../book/practice/p11/solution/steps/03/)의 회전 검사를 2단계 앱에 붙이면 가로로 돌린 뒤 30초 자막을 기다리다 실패했다. 매니페스트와 화면을 바꾼 뒤 기기 검사 세 건을 통과했다.
- [4단계](../../book/practice/p11/solution/steps/04/)의 위치 검사를 3단계에 붙이면 A로 돌아왔을 때 30초 자막이 없어 실패했다. DataStore 1.1.7을 적용한 첫 검사에서는 저장소를 읽고 난 뒤 잘못된 스레드에서 재생기를 조작하는 예외가 발생했다. 메인 스레드에서 항목을 교체하도록 수정한 뒤 기기 검사 네 건을 통과했다. JUnit 규칙이 매 검사 시작 전 위치 설정을 지우고 나서 Activity를 시작한다.
- 5단계에서는 상태 조합 검사가 참조한 함수가 없어 컴파일에 실패한 뒤 `describe`를 구현했다. 완성 ZIP에서 로컬 단위 검사 한 건과 기기 검사 네 건이 통과했다. 화면 안의 시계와 자막은 별도 촬영본에서 대조했다.

### 내려받은 두 프로젝트

로컬 출판 결과를 HTTP로 제공한 뒤 curl로 시작·완성 ZIP을 내려받았다. 두 응답 모두 200이었다. unzip으로 풀어 원본 파일과 대조하고 실행 가능한 Wrapper로 각각 debug APK를 빌드했다. 별도 시작 ZIP 사본에는 출판된 본문의 코드 블록과 편집 지시를 순서대로 적용했다. 최종 `app` 폴더의 모든 입력 파일이 완성본과 바이트 단위로 같았다.

| 설치한 판본 | 설치 APK의 SHA-256 | 계정이나 기존 기록이 없는 실습 앱에서 확인한 결과 |
|---|---|---|
| 시작 ZIP | `fc88f9c8bdb86af09f85fe48230c79e731a9967dea221631b8e4f41ca17b8126` | A와 두 파일 경로 |
| 시작 ZIP에 본문을 적용한 앱 | `dae1df97ac40b8e73cdde8e7d13b4ad2d613a3fcb3e73d72f62042bfe913567c` | A 30초 파도 → B 0초 노을 → A 30초 파도 |
| 완성 ZIP | `7e00f6f286b1a2e66db05b745dd3123cd0b33264561b4ffe16f18075c167ce64` | A 30초 파도 → B 0초 노을 → A 30초 파도 |

각 설치본의 해시를 해당 빌드의 APK와 대조했다. 본문으로 만든 앱, 완성 앱, 5단계 촬영 앱의 APK 전체 해시는 서로 달랐다. 세 APK 내부의 ZIP 항목별 이름과 압축을 푼 내용의 SHA-256은 전부 일치했다. 마지막으로 보인 30초는 A를 다시 선택하기만 한 결과다. 재선택 뒤 탐색 버튼을 또 누르지 않았다.

### 전체 영상과 기준 시각

출판 함수가 실제 녹화 길이를 누적해 전체 재생 목록에 넣은 장면별 시작 시각이다. 5단계에서 버퍼링, Media3, AVPlayer를 순서대로 재생한다. 표시는 가장 가까운 초로 반올림한다.

| 실습 | 누적 초 | 표시 |
|---|---:|---|
| [영상 출력](http://127.0.0.1:8786/#book/p11-1) | 0 | 00:00 |
| [탐색과 자막](http://127.0.0.1:8786/#book/p11-2) | 8.209 | 00:08 |
| [회전과 PiP](http://127.0.0.1:8786/#book/p11-3) | 26.626 | 00:27 |
| [위치 복원](http://127.0.0.1:8786/#book/p11-4) | 55.626 | 00:56 |
| [버퍼링](http://127.0.0.1:8786/#book/p11-5) | 74.626 | 01:15 |
| [5단계 · Media3](../../media/p11-media3.mp4) | 93.626 | 01:34 |
| [5단계 · AVPlayer](../../media/p11-avplayer.mp4) | 105.093 | 01:45 |
| 전체 종료 | 118.093 | 01:58 |

3단계 영상은 마지막에 다시 탐색한 부분을 제외했다. 4단계는 마지막 정지 화면을 약 1.3초 연장했고 5단계는 두 번째 요청 결과까지 담았다. 4·5단계 사진과 영상은 앱 주변 여백을 잘랐다. 한국어 WebVTT의 시각이 각 영상 안에 있고 P11의 다섯 단계와 기초 지식이 양방향으로 연결되는지 출판 데이터에서 확인했다. 실기기·독립 독자·Studio 조작 결과로 확대하지 않는다.

[PiP 설정과 생명주기](https://developer.android.com/develop/ui/views/picture-in-picture) · [DataStore 읽기와 갱신](https://developer.android.com/topic/libraries/architecture/datastore) · [MediaCodec 버퍼 처리](https://developer.android.com/reference/android/media/MediaCodec)

## 5단계 뒤 비교 · Media3와 AVPlayer

[비교용 Android 화면](../../book/practice/p11/solution/steps/compare/)은 [2단계](../../book/practice/p11/solution/steps/02/)의 `Playback.kt`를 그대로 쓰고 A만 연다. [iOS 프로젝트](../../book/practice/p11/solution/iOS/)는 같은 `app/src/main/assets`에서 두 파일을 번들로 복사한다. AtlasPhone(API 36.1)의 설치 APK와 Xcode 27.2(27B52)가 iPhone 17 시뮬레이터(iOS 27.2)용으로 만든 앱 번들에서 입력 파일을 꺼내 원본과 바이트 단위로 대조했다.

| 입력 | SHA-256 |
|---|---|
| a.mp4 | `b22842e80cddb4590b63f76038900ed67eef0b7900e6cfe5c6d6fb44ff8febfe` |
| a.vtt | `4e6fdf2e1261c0e3658b6d01a4b8f6e1fe3b344fdf9109c4b7aae7ac3ba78f97` |

시작 ZIP과 완성 ZIP에 iOS 프로젝트와 비교 소스를 더한 뒤 8817번 로컬 HTTP 서버에서 두 ZIP을 다시 받았다. 각각 200 응답을 확인하고 압축을 풀어 원본과 파일별로 대조했다. 두 Android 프로젝트 모두 Wrapper로 debug 빌드와 단위 검사 작업을 마쳤고, 두 iOS 프로젝트에서 각각 시작 화면 검사와 비교 검사를 실행했다. 별도 시작 ZIP 사본에 본문 지시대로 Kotlin 파일 세 개와 Swift 파일 두 개를 반영한 뒤 양쪽 기기 테스트에서 각 한 건이 통과했다. 이 사본의 iOS 폴더는 완성 ZIP의 iOS 폴더와 일치했다. Android 5단계 앱과 비교 앱은 화면이 다르다.

- Media3는 2단계 앱에 비교 검사를 붙였을 때 첫 자막을 통과한 뒤 ‘재생 확인’을 기다리다 실패했다. 비교 화면과 위치 변화 검사를 붙인 뒤 재생·일시정지·탐색 검사 한 건이 통과했다. 촬영한 설치 APK는 빌드 APK와 같았다. SHA-256은 `2797fb284534b897e7741ab466f97f55da109632102e3ba7af940bc5fff30fee`다.
- AVPlayer는 첫 장면과 재생 버튼만 있던 화면에서 ‘A · 0초 · 파도’ 검사가 실패했다. 자막과 조작 기록을 추가한 뒤 XCUITest가 여섯 줄 중 세 확인 줄, 30초 자막과 30000 ms 정지를 찾았다. 영상 픽셀은 녹화에서 따로 확인했다.

| 조작 | [Media3의 기록](../../book/assets/p11-media3-time.jpg) | [AVPlayer의 기록](../../book/assets/p11-avplayer-time.jpg) |
|---|---|---|
| 재생 | +0 ms 재생 표시 → +352 ms 위치 340 ms | +0 ms 대기 → +154 ms 위치 137 ms |
| 일시정지 | +3388 ms 위치 3373 ms → +3654 ms 위치 3382 ms | +3393 ms 위치 3377 ms → +3559 ms 같은 위치 |
| 30초 이동 | +5466 ms 위치 30000 ms 버퍼링 → +5609 ms 정지 | +6776 ms 위치 3377 ms 정지 → +6789 ms 위치 30000 ms 정지 |

두 실행의 경과 시간은 각각 재생 요청을 기준으로 잡았다. 완료 조건을 만족한 뒤 앱이 처음 확인한 시각을 적었다. 150 ms 정지 관찰과 약 20 ms 간격의 상태 확인이 들어가므로 하드웨어 출력 시간이나 플랫폼 성능 비교에 쓰지 않는다. [Media3 녹화](../../media/p11-media3.mp4)와 [AVPlayer 녹화](../../media/p11-avplayer.mp4) 모두 첫 자막과 시계가 움직이는 구간, 정지, 이동 후 A 00:30과 ‘A · 30초 · 파도’를 확인했다. 별도 한국어 자막을 제공한다.

녹화와 사진에서 시스템 표시 영역과 여백을 잘랐다. Android 녹화는 마지막 정지 화면을 3초 연장했다. iOS는 촬영용 UI 테스트 사본에서 첫 재생 전 대기만 14초 늘리고 앱 실행 전후와 첫 대기 일부를 제외했다. 설치 앱 코드는 같다. 최초 녹화에서 초반이 빠진 것으로 판단했으나, 다시 확인할 때는 가변 프레임 영상의 탐색 오차를 피하려고 처음부터 디코딩한 뒤 필요한 구간을 잘랐다. 완성한 영상의 첫 장면부터 마지막까지 1초 간격으로 확인했다.

[Media3 첫 프레임 알림](https://developer.android.com/reference/androidx/media3/common/Player.Listener#onRenderedFirstFrame()) · [AVPlayer 탐색의 허용 오차와 완료](https://developer.apple.com/documentation/avfoundation/avplayer/seek%28to%3Atolerancebefore%3Atoleranceafter%3Acompletionhandler%3A%29) · [iOS PiP 기기 지원](https://developer.apple.com/documentation/avkit/avpictureinpicturecontroller/ispictureinpicturesupported%28%29) · [현재 PiP 진입 가능 여부](https://developer.apple.com/documentation/avkit/avpictureinpicturecontroller/ispictureinpicturepossible)

iOS의 자막은 앱에서 이 실습 파일 형식만 읽어 그렸다. 실기기, 시스템 자막 선택, iOS PiP와 IDE 조작은 시험 범위에 포함하지 않았다.
