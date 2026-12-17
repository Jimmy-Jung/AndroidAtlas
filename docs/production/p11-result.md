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
