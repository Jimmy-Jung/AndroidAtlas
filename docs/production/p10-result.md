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
