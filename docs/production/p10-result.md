<!-- Author: JunyoungJung · Created: 2026-12-17 -->

# P10 음악 플레이어 · 실행과 촬영 기록

[실습 시작](http://127.0.0.1:8786/#book/p10-1) · [촬영 계획](../../production/p10.toml) · [검수 목록](../../production/p10-release.json) · [시작본](../../book/practice/p10/starter/) · [단계별 소스](../../book/practice/p10/solution/steps/)

## 두 곡과 한 세션

[직접 합성한 두 곡](../../book/practice/p10/starter/MEDIA.md)은 FFmpeg 검사에서 각각 36초와 60초, AAC LC 모노 24 kHz로 확인했다. 시작본을 실행해 두 곡의 제목과 asset 주소를 확인했다. 기기 녹화에는 오디오가 없다. 아래 판정은 앱과 시스템의 상태, 재생 위치와 이벤트를 근거로 한다.

| 조작 | 실제로 확인한 결과 | 자료 |
|---|---|---|
| 1단계 재생 후 두 번째 곡 선택, 일시정지 | 새벽 부두 00:02 / 00:36 재생 중, 여름 언덕 00:02 / 01:00 정지 상태 | [첫 곡](../../book/assets/p10-pier.jpg) · [둘째 곡](../../book/assets/p10-hill.jpg) · [10초 영상](../../media/p10-tracks.mp4) |
| 2단계 재생 후 곡 전환, 홈 | 여름 언덕 00:02 / 01:00, 세션 cfd57d97. 홈에서 시스템 세션 PLAYING, 서비스 isForeground=true | [홈 이동 전](../../book/assets/p10-leave.jpg) |
| 같은 태스크로 복귀 | 기존 세션과 곡 유지, 00:09 / 01:00 재생 중 | [복귀](../../book/assets/p10-return.jpg) · [15초 영상](../../media/p10-home.mp4) |

앱을 시작해 홈으로 이동하고 같은 태스크를 앞으로 불러올 때까지 Logcat에서 ExoPlayer Init과 MusicLab create가 한 번씩 나왔다. 화면 연결을 끊은 시각 19:50:15.406에 hill 4193ms, 다시 연결한 19:50:18.293에 hill 7194ms였다. 두 시점 모두 playing=true였다. 홈에서 `dumpsys media_session`으로 같은 세션 ID와 제목, `dumpsys activity services org.androidatlas.music`으로 포그라운드 실행을 대조했다. 화면의 시간과 콜백의 시간은 읽은 순간이 다르다.

사진은 앱 영역을 잘라 축소했다. 영상은 540×1200, 20fps이며 첫 영상의 끝에 정지 화면을 약 0.24초 연장했다. [곡 전환 자막](../../media/p10-tracks.vtt)과 [홈 이동 자막](../../media/p10-home.vtt)은 각각의 화면 전환에 맞췄다. 출판 데이터에서 두 단계의 시작 시각은 00:00과 00:10이다.

## 빌드와 재현

Gradle Wrapper 9.5.0, JBR 21.0.10, AGP 9.3.3, Kotlin Compose 플러그인 2.2.10, Compose BOM 2026.02.01, Media3 ExoPlayer·Session 1.11.1을 사용했다. compile SDK 36.1, target SDK 36, min SDK 24다. 앱 ID는 `org.androidatlas.music`, 변형은 debug다. 빌드와 설치에는 Gradle과 adb를 사용했다. AtlasPhone 에뮬레이터 API 36.1, 1080×2400에서 실행했다.

- 시작본에서 36초 표시를 기다린 검사가 실패했고 1단계에서는 두 곡 전환 검사가 통과했다. 화면을 멈추고 복귀하는 검사는 1단계에서 세션 번호를 찾지 못했다.
- 2단계에서는 앞선 검사가 멈춘 두 번째 곡을 서비스가 유지해 첫 곡의 길이를 기다리는 조건이 실패했다. 각 검사가 대상 곡을 직접 선택하게 수정하고 같은 실행에서 계측 검사 두 건이 통과했다. 복귀 검사는 Activity를 CREATED에 3.5초 두었다가 RESUMED로 되돌려 세션, 제목, 진행된 위치와 재생 상태를 대조한다. 실제 홈 이동은 별도 녹화로 확인했다.
- 로컬 출판 결과의 두 ZIP에서 원본 파일 전체와 Wrapper 실행 권한을 대조했다. 시작 ZIP에 컴파일한 원고의 코드 일곱 블록을 순서대로 반영하고 두 단계에서 빌드에 사용한 앱 소스와 설정, 음원에 바이트 차이가 없음을 확인했다.
- 촬영 당시 debug APK와 설치본의 SHA-256이 각 단계에서 일치했다. 1단계는 `0ce00e363015af5b6364746dc94036c5fa7ac328c50f66ed8574d5428141623e`, 2단계는 `49a3eb75ca06917c9a785ea5a64709300ea043f0450180cfa41819125d8da88e`다.

이 구간에서는 기기 스피커의 음향 출력, 장시간 재생, 강제 종료 복원, 실기기와 별도 학습자의 실행을 확인하지 않았다. [재생 이벤트](https://developer.android.com/media/media3/exoplayer/listening-to-player-events), [백그라운드 재생](https://developer.android.com/media/media3/session/background-playback), [컨트롤러 연결과 해제](https://developer.android.com/media/media3/session/connect-to-media-app), [서비스 유형](https://developer.android.com/develop/background-work/services/fgs/service-types), [오디오 포커스](https://developer.android.com/media/optimize/audio-focus)를 원고와 대조했다.

## P10.3 시스템 카드에서 복귀

[3단계 원고](../../book/content/01-실습/11-음악%20플레이어/03-시스템%20제어.md) · [시스템 카드](../../book/assets/p10-card.jpg) · [복귀 화면](../../book/assets/p10-paused.jpg) · [영상](../../media/p10-system.mp4) · [한국어 자막](../../media/p10-system.vtt)

2단계에 계측 검사를 추가했다. 처음에는 컨트롤러에서 재생이 시작된 직후 화면이 갱신되기 전에 정지를 요청해 제목 확인에 실패했다. 실제 카드에 두 번째 곡과 재생 중이 표시된 다음 시스템 미디어 키로 일시정지를 보내자 정지 확인까지 통과했고 컨트롤러의 화면 복귀 대상이 null이라 실패했다. [3단계 서비스](../../book/practice/p10/solution/steps/03/MusicService.kt)를 적용한 뒤 [계측 검사](../../book/practice/p10/solution/app/src/androidTest/java/org/androidatlas/music/SystemControlTest.kt)가 통과했다.

별도 실행에서 에뮬레이터의 알림창을 내리고 미디어 카드 일시정지와 제목을 차례로 눌렀다. 20:19:31.120에 세션 93876c59는 hill 2493ms에서 화면과 분리됐다. 20:19:35.691에 playing=false가 됐다. 시스템의 media_session에는 여름 언덕과 PAUSED, 위치 6825ms가 표시됐다. 20:19:38.148에 다시 연결한 컨트롤러는 같은 세션의 hill 7042ms와 playing=false를 돌려줬고 화면에 00:07이 남았다. 두 위치 값에는 217ms 차이가 있어 밀리초 일치를 판정 기준으로 사용하지 않았다. 처음 녹화에서 앱 복귀가 끝까지 보이지 않아 전환을 기다린 뒤 다시 촬영했다.

## P10.4 포커스 상실과 종료

[4단계 원고](../../book/content/01-실습/11-음악%20플레이어/04-포커스와%20종료.md) · [포커스 상실 영상](../../media/p10-loss.mp4)과 [자막](../../media/p10-loss.vtt) · [시스템 제어와 종료 영상](../../media/p10-end.mp4)과 [자막](../../media/p10-end.vtt)

| 실행 | 관찰한 결과 |
|---|---|
| 포커스 처리를 맡기기 전 | 다른 앱이 GAIN을 획득한 뒤에도 재연결한 hill은 7682ms에서 playing=true여서 정지 검사가 실패했다. |
| ExoPlayer에 처리를 맡긴 뒤 | 재검사에서 focus loss와 ready=false를 기록하고 4140ms에 멈췄다. 별도 촬영에서 dumpsys audio의 포커스 보유자가 org.androidatlas.music에서 org.androidatlas.focus로 바뀌었다. [FocusLab](../../book/assets/p10-focus.jpg)의 획득 표시와 세션 83b0b8bd의 변경 사유를 대조했다. 반납 후 [같은 곡의 5초](../../book/assets/p10-stop.jpg)가 보였다. |
| 재생 중 종료 | 버튼 추가 전에는 종료 위치를 눌러도 해제 기록이 없었다. 추가한 뒤 세션 1a5e1f93에서 재생 중 버튼을 누르자 20:21:23.261과 .264에 각각 플레이어와 세션 해제를 기록했다. |
| 홈 → 카드 일시정지 → 복귀 → 종료 | 첫 녹화는 홈 화면이 보이기 전에 끝나 재촬영했다. 20:24:21.693에 분리한 세션 5a7d7394의 hill 2777ms가 20:24:29.462에 7803ms로 돌아왔다. 정지 상태를 읽고 종료했다. 20:24:34.417에 player=185808655, .475에 같은 세션의 해제 호출이 끝났다. 이 실행에서 create 한 번, attach 두 번을 기록했다. adb로 조회한 앱 서비스는 (nothing), 시스템 세션은 0개였다. |

## 출판본 재현과 검증 범위

- macOS에서 1·2단계와 같은 JBR·Gradle·Media3·SDK 구성으로 빌드했다. [FocusLab](../../book/practice/p10/solution/focus/)은 compile SDK 36, min 26, target 36으로 만든 별도 앱이다. 3단계 촬영 APK의 SHA-256은 `af1add873652ab5a06cd25b12d8801fbc00a7f282322ec5ecdd7704e5c919bb1`, 4단계는 `273b4306118f2882505d239a570fc93677be841690a1499fe7e8359b4ceb3ef9`다. 각각 설치본과 일치했다. 녹화 기기는 AtlasPhone API 36.1, 1080×2400 에뮬레이터다.
- 3·4단계 사진은 기기 화면에서 관련 영역을 잘랐다. 무음 화면 녹화를 540×1200, 20fps로 줄였다. 시스템 제어는 17초로 자르고 포커스와 종료는 마지막 화면을 연장해 각각 16초, 19초로 맞췄다. 외장 작업 폴더의 `evidence/p10/compose/p10-3`과 `p10-4`에 원본 및 배포 파일 해시와 관찰 내용을 기록했다.
- 로컬 HTTP로 시작 ZIP과 완성 ZIP을 내려받아 원본 38개, 54개 파일과 비교하고 Wrapper 실행 권한을 확인했다. 두 ZIP에서 debug APK를 빌드했다. 별도로 시작본에 Atlas가 컴파일한 16개 코드 인용을 순서대로 대조·적용하고 설정에서 모듈을 추가했다. 시작본에서 그대로 사용하는 Playlist도 포함한 인용 수다. 단계 보관본과 완성본 전용 계측 검사 2개를 뺀 45개 입력 파일이 일치했다. 재구성본과 완성본의 음악 앱 APK 해시는 모두 `88eea536614b049ba728b79f37b4a3ce14bc8748f73f4ad6b26faf9607383c72`였다.
- 재구성본의 재연결 검사 1개와 완성본의 곡 전환·재연결·시스템 제어 계측 검사 3개가 통과했다. 로컬 JVM 검사에는 소스가 없다. 완성본 설치 후 두 번째 곡을 고르고 실제 홈으로 이동했다. 20:27:11.285에 세션 ca2be69b의 hill 1893ms에서 연결을 놓고 20:27:15.488에 hill 6096ms로 다시 연결했다. 직후 화면에 같은 세션의 여름 언덕 00:07, 재생 중이 표시됐다.
- Chrome과 Playwright CLI로 첫 절의 전체 진행 영상과 0:00, 0:10, 0:25, 0:42의 실습 주소를 확인했다. 3단계를 선택하고 재생 속도를 높여 4단계의 두 장면까지 영상과 자막이 바뀌는지, 접었을 때 멈추는지 확인했다. 3단계에서 알림 지식으로 이동한 후 응용 링크로 돌아왔다.
- [오디오 포커스](https://developer.android.com/media/optimize/audio-focus), [세션 복귀 대상](https://developer.android.com/reference/androidx/media3/session/MediaSession.Builder), [알림 채널](https://developer.android.com/develop/ui/views/notifications/channels), [PendingIntent](https://developer.android.com/reference/android/app/PendingIntent)와 대조했다. FocusLab은 포커스 획득·반납만 한다. 실기기의 음향, 전화 수신·일시 포커스·음량 감소, IDE 실행 버튼, 장기 실행 중 시스템의 서비스 종료는 확인하지 않았다.

## 재연결 검사와 곡 전환 검사가 같은 대기 함수를 쓴 판본

기존 녹화의 앱 동작은 그대로 두었다. 계측 검사에서 `screen.awaitText`를 먼저 호출하면 참조 오류가 났다. [같은 폴더의 확장 함수](../../book/practice/p10/solution/app/src/androidTest/java/org/androidatlas/music/AwaitText.kt)를 추가한 뒤 다시 확인했다.

- 로컬 HTTP로 받은 시작 ZIP 38개 파일과 완성 ZIP 55개 파일을 각각 원본과 비교했다. ZIP SHA-256 앞 12자리는 `1dc1b813b382`, `656cae52ac19`다.
- 완성본부터 빌드하지 않아도 되도록 4단계에 대기 함수 원문을 넣었다. 시작본에서 네 단계의 코드 인용 17개를 순서대로 확인·적용하고 모듈을 등록했다. 단계 보관본과 완성본 전용 검사 2개를 제외한 46개 파일이 완성본과 일치했다.
- 두 ZIP과 재구성본의 앱을 빌드했다. 재구성본과 완성본에서 FocusLab도 빌드했고 음악 앱 debug APK SHA-256 앞 12자리는 둘 다 `88eea536614b`였다. AtlasPhone에서 재구성본의 재연결 검사 1건과 완성본의 곡 전환·재연결·시스템 제어 검사 3건이 통과했다.
