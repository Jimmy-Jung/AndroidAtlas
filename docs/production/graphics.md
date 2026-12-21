<!-- Author: 정준영 · Created: 2026-12-21 -->
# FrameLab 검증 기록

[연습 프로젝트와 재현 절차](../../labs/graphics/README.md) · [Perfetto 설정](../../labs/graphics/scroll.pbtxt) · [분석 쿼리](../../labs/graphics/frames.sql)

2026년 12월 21일, API 36 에뮬레이터 한 대(세로 1080 × 2400)에서 두 debug APK를 설치했다. 실기기나 P09·P11의 성능을 재는 실험은 아니다. 빌드에는 외장 작업 사본을 사용했다. 숫자 변경과 복원 이후 각 모듈의 소스와 빌드 설정을 저장소와 대조했다.

## #32 · 프레임 지연

대상은 `org.androidatlas.frame`의 120행 목록이다. `am start -W -S`로 첫 행부터 시작해 동일한 APK에서 `slow`만 바꿨다. 1차는 true → false, 2차는 false → true 순이다. 시작 뒤 대기는 각각 1.8초와 2.5초로 회차 안에서 동일하게 유지했다. Perfetto를 4.5초간 켰고 수집 요청 1초 뒤 `input swipe 500 1500 500 500 850`을 한 번 실행했다. Trace Processor v60.0으로 각 파일의 앱 프레임과 앱 스레드 구간을 집계했다.

| 회차 | slow | 완료된 앱 프레임 | App Deadline Missed 포함 | Compose:recompose | MeterCommit 횟수 / 합계 |
|---|---|---:|---:|---:|---:|
| 1 | true | 5 | 5 | 12 | 5 / 203.647 ms |
| 1 | false | 43 | 13 | 53 | 44 / 0.036 ms |
| 2 | false | 50 | 13 | 59 | 50 / 0.039 ms |
| 2 | true | 17 | 17 | 25 | 18 / 699.858 ms |

`Compose:recompose`는 앱의 해당 이름을 가진 추적 구간 수다. `MeterCommit`은 `SideEffect`에서 별도로 표시한 구간이다. 특정 함수의 재구성 횟수와 동일하다고 해석하지 않았다. `Thread.sleep(38)`은 의도적으로 주입한 대기다. 전체 기록의 수치에는 호스트 상태, 프레임 예측 오차와 합성기 지연도 영향을 줄 수 있다.

### 2차 기록에서 고른 두 구간

[교재 도식](../../book/assets/frame-timeline.svg)은 `actual_frame_timeline_slice.ts`를 각 행의 0으로 맞췄다. 예상 종료는 `expected.ts + expected.dur - actual.ts`이다. 아래 작업의 시각은 시작 기준이고 단위는 ms다.

| 작업 | 33696 · false | 35576 · true |
|---|---:|---:|
| 예상 종료 | 15.943 | 16.345 |
| 실제 앱 프레임 길이 | 10.055 | 51.614 |
| doFrame 안의 재구성 횟수 / 소요 시간 | 1 / 1.158 | 1 / 2.157 |
| MeterCommit 시작 / 소요 시간 | 6.895 / 0.000 | 6.303 / 38.433 |
| measure / layout / draw-VRI 시작 | 7.035 / 7.752 / 8.624 | 45.011 / 45.956 / 46.755 |
| RenderThread의 DrawFrames / 바깥 queueBuffer 시작 | 9.125 / 9.862 | 47.296 / 48.086 |
| 연결한 디스플레이 프레임 | 33703 | 35612 |
| 앱 표시 판정 | On-time Present | Late Present |

첫 열의 `jank_type`은 `None`, 둘째 열은 `Prediction Error, App Deadline Missed`였다. 둘째 열에서 대기가 끝나기 전에 앱이 예상 종료를 넘었다. 앱의 표시 판정과 디스플레이 프레임 자체의 판정은 다를 수 있다. SurfaceFlinger 쪽 연결과 펜스 관련 기록은 있었고 하드웨어 GPU 실행 시간은 따로 확인하지 못했다. 0.000은 세 자리에서 반올림된 값이다.

## #33 · 가상 메모와 수신 결과

제공자를 먼저 설치한 뒤 수신 앱을 실행했다. `pm list packages -U`에서 frame과 inbox의 UID가 각각 10239, 10240이었다. 두 앱 모두 `org.androidatlas.frame.SHARE`가 허용됐고 선언 수준은 `signature`였다.

| 입력 | 화면 | AtlasInbox 태그 | 수신 앱의 state.xml |
|---|---|---|---|
| 7 | [수신 · 파도](../../book/assets/frame-7.png) | accepted | 수신 · 파도 |
| 8 | [거절](../../book/assets/frame-8.png) | rejected | 거절 |

첫 화면 전환 직후 8번을 눌렀을 때는 새 로그가 생기지 않고 직전 제목이 남았다. 전환이 끝난 뒤 다시 누르자 거절 로그와 화면을 확인했다. 이 결과는 수신자 내부의 번호 검사다. 다른 서명으로 설치한 앱을 이용한 접근 차단 시험은 하지 않았다.

송신 앱의 `draft.xml`에 가상 값 `PRIVATE_NOTE_ATLAS_714`가 있었다. 수신 앱의 `state.xml`과 조사 시점 두 앱 PID의 Logcat에는 이 문자열이 없었다. 앱 재시작 전후 로그를 나눠 확인했다. 두 APK의 `aapt2 dump permissions`에 INTERNET이 없었고 `dumpsys netstats detail`에 해당 UID의 트래픽 내역이 나타나지 않았다. 전경 상태를 나타내는 `mUidCounterSetMap` 항목은 통신량에서 제외했다. 두 앱은 기기 안에서만 데이터를 교환한다. 서버 패킷 검사와 Keystore 암호화는 이 프로젝트의 실행 결과에 포함하지 않는다.

## #34 · 빌드와 축소

Gradle Wrapper 9.5.0, Studio JBR 21.0.10, AGP 9.3.3, Compose 플러그인 2.2.10을 사용했다. `:app:dependencyInsight --dependency androidx.compose.material3:material3 --configuration debugRuntimeClasspath`에서 BOM 2026.02.01에 따른 Material 3 1.4.0 선택을 확인했다.

`:inbox:assembleDebug --build-cache --profile`에 대해 `InboxActivity.java`의 `setTextSize`만 바꿨다. 변경 시 `--info`로 Java 한 클래스의 증분 컴파일을 확인했다. 아래 시간은 HTML 프로필의 Java 작업 한 건에 해당한다.

| 조건 | compileDebugJavaWithJavac | processDebugResources | mergeProjectDexDebug | packageDebug |
|---|---|---|---|---|
| 26 재실행 | UP-TO-DATE · 0.142초 | UP-TO-DATE | UP-TO-DATE | UP-TO-DATE |
| 27 | 실행 · 0.201초 | UP-TO-DATE | 실행 | 실행 |
| 26 복원 | FROM-CACHE · 0.018초 | UP-TO-DATE | FROM-CACHE | 실행 |

동일한 `:inbox:assembleRelease`에서 `-Pshrink=off`를 넣고 뺐다. `unzip -l`의 비압축 크기는 `classes.dex` 2,071,592 → 3,396바이트, `resources.arsc` 620 → 564바이트다. `aapt2 dump resources`에서 `string/unused`는 축소 전만 보였다. R8 9.3.28의 `usage.txt`에는 `CardRule.unused()`가, `mapping.txt`에는 `allowed`가 `onReceive`에 합쳐진 위치가 남았다.

다음은 매핑에 맞춰 구성한 예시다. 실제 앱 장애는 아니다. `labs/graphics`에서 축소한 release 판본으로 실행한다.

```bash
printf '    at org.androidatlas.inbox.Notice.onReceive(SourceFile:3)\n' > sample.txt
retrace inbox/build/outputs/mapping/release/mapping.txt sample.txt
```

```text
    at org.androidatlas.inbox.CardRule.allowed(CardRule.java:6)
    at org.androidatlas.inbox.Notice.onReceive(Notice.java:16)
```

다른 버전에서는 매핑의 `CardRule.allowed`에 대응하는 원본 줄과 축소 후 줄을 다시 확인한다. 이 비교에는 Android Studio에서 만든 빌드 보고서 대신 Wrapper의 HTML 프로필과 명령행 도구를 사용했다.
