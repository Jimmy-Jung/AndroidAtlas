<!-- Author: 정준영 · Created: 2026-12-21 -->
# FrameLab

한 APK에 스크롤 대기 시간을 넣고 뺄 수 있는 강의 목록과 제목 한 칸만 받는 수신 앱입니다. **V12.3·4, V19.4**에서는 목록, **V14.5, V20.1·2**에서는 두 앱, **V16.1·2·4·5**에서는 빌드 기록을 씁니다. [실제 측정과 해석 범위](../../docs/production/graphics.md)를 함께 보세요.

## 설치

저장소의 `labs/graphics`에서 실행합니다. 검증 환경은 Studio에 포함된 JBR 21, Android SDK 36, API 36 에뮬레이터 한 대입니다. 앱의 최소 API는 31입니다. `adb devices`에서 사용할 기기 한 대를 확인하고 여러 기기가 연결됐다면 `ANDROID_SERIAL`에 해당 일련번호를 지정하세요.

```bash
./gradlew :app:assembleDebug :inbox:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r inbox/build/outputs/apk/debug/inbox-debug.apk
```

두 앱을 같은 환경에서 빌드하세요. 제공자가 권한을 선언하는 FrameLab을 먼저 설치합니다. 기존 설치본과 서명이 다르다는 오류가 나면 같은 디버그 키로 빌드한 판본을 찾거나 별도 연습 기기를 사용하세요.

## 7과 8 보내기

Atlas Inbox를 열었다가 FrameLab으로 돌아와 **7 보내기**를 누릅니다. `adb logcat -s AtlasInbox:I`에서 `accepted`가 찍히면 수신함을 다시 엽니다. ‘수신 · 파도’가 보입니다. **8 보내기**를 누르면 `rejected`가 찍히고 수신함이 ‘거절’로 바뀝니다. 수신함은 `onResume`에서 마지막 결과를 읽습니다. 새 로그가 없으면 화면이 완전히 전환된 뒤 다시 누릅니다.

## 같은 목록에서 두 기록 만들기

아래 예시는 세로 1080 × 2400에서 실행합니다. 다른 크기라면 `adb shell wm size`로 확인하고 목록 안에서 시작하고 끝나게 두 조건의 좌표를 함께 바꾸세요. `slow=true`는 수업용으로 메인 스레드를 멈춥니다.

```bash
for slow in false true; do
  adb shell am start -W -S -n org.androidatlas.frame/.MainActivity --ez slow "$slow"
  sleep 2.5
  adb shell perfetto --txt -c - -o "/data/misc/perfetto-traces/atlas-$slow.pftrace" < scroll.pbtxt &
  recording=$!
  sleep 1
  adb shell input swipe 500 1500 500 500 850
  wait "$recording"
  adb pull "/data/misc/perfetto-traces/atlas-$slow.pftrace" "$slow.pftrace"
done
```

[Perfetto](https://ui.perfetto.dev/)의 **Open trace file**로 파일을 하나씩 여세요. `MeterCommit`이 없으면 목록이 움직였는지, 수집할 기기와 설치한 앱의 패키지 이름이 맞는지 확인합니다. 기록에는 다른 프로세스 정보가 섞일 수 있으므로 원본을 공개 저장소에 올리지 마세요.

**Query (SQL)**에서 [분석 쿼리](frames.sql)를 한 문장씩 실행합니다. 첫 표에서 마감을 넘긴 앱 프레임을 찾고 다음 표에서 재구성 구간 수와 지연을 비교합니다. 마지막 표의 `surface_frame_token`으로 `Choreographer#doFrame`과 `DrawFrames`를 검색합니다. 표시 결과는 `present_type`으로 따로 읽습니다. 실제 화면 전체를 녹화한 영상과 달리 이 기록은 각 작업의 시각을 보여 줍니다.

## 코드 한 줄과 축소 결과

`./gradlew :inbox:assembleDebug --build-cache --profile --info`를 두 번 실행한 뒤 `InboxActivity.java`의 `setTextSize(26)`을 27로 바꾸고, 다시 26으로 돌려 매번 같은 명령을 실행합니다. `build/reports/profile`의 **Task Execution**에서 `compileDebugJavaWithJavac`와 `processDebugResources`의 상태를 찾습니다.

같은 release APK에서 축소만 끄려면 `./gradlew :inbox:assembleRelease -Pshrink=off`를 씁니다. `inbox/build/outputs/apk/release/inbox-release-unsigned.apk`를 따로 복사하고 `./gradlew :inbox:assembleRelease`를 실행하세요. 두 결과를 APK Analyzer에서 열어 `string/unused`와 `CardRule`을 비교합니다. 매핑 파일과 예시 오류의 사용법은 [검증 기록](../../docs/production/graphics.md)에 있습니다.
