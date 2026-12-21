<!-- 정준영 · 2026-12-21 -->

# RuntimeLab 실행 기록

[실습 소스](../../labs/runtime) · [앱과 콜백](../../labs/runtime/app/src/main/java/org/androidatlas/runtime/MainActivity.kt) · [두 계측 테스트](../../labs/runtime/app/src/androidTest/java/org/androidatlas/runtime/InputTest.kt)

2026년 12월 21일 Android 16 에뮬레이터 한 대(sdk_gphone64_arm64, API 36, 1080 × 2400)에서 확인했다. 모든 관찰은 `org.androidatlas.runtime` 디버그 앱에 한정한다. P00~P13 완성본이나 실기기의 관찰과 구분한다.

## 재현 준비

Android SDK 36.1과 JDK 21을 준비한다. 저장소의 `labs/runtime`을 별도 프로젝트로 열고 에뮬레이터 한 대만 연결한다. 다음 명령은 그 폴더에서 실행한다. Gradle Wrapper 9.5.0, AGP 9.3.3, Kotlin Compose 플러그인 2.2.10을 사용했다.

```sh
./gradlew --max-workers=2 :app:assembleDebug :app:assembleDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w org.androidatlas.runtime.test/androidx.test.runner.AndroidJUnitRunner
```

검증에서는 외장 작업 사본에서 `--offline`을 추가했다. 앱과 계측 APK를 빌드했고 최종 소스 파일을 작업 사본과 바이트 단위로 대조했다. 처음 사용한 Espresso 3.5.1에서 `InputManager.getInstance`를 찾지 못해 테스트 두 건이 모두 실패했다. Espresso 3.7.0과 AndroidX Test Ext JUnit 1.3.0으로 변경하고 테스트 APK를 다시 설치해 `OK (2 tests)`를 확인했다. 이 변경은 버전 카탈로그의 테스트 의존성에 한정했다.

## #29 · 시작과 복귀

초기 상태에서 `MAIN`과 `LAUNCHER`로 시작 요청을 보냈다. 실제 아이콘 터치나 Zygote 내부의 코드 실행을 녹화한 것은 아니다. 셸 명령과 Logcat에서 비교한 항목은 다음과 같다.

```sh
adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n org.androidatlas.runtime/.MainActivity
adb shell ps -A -o PID,PPID,USER,NAME
adb shell cat /data/user/0/org.androidatlas.runtime/files/marker.txt
adb shell run-as org.androidatlas.runtime cat files/marker.txt
adb logcat -d -s RuntimeLab:I
```

- `COLD`로 시작했다. `zygote64`의 PID 484가 `system_server`(683)와 앱(4011)의 부모 PID였다. 앱 로그는 `Application.create → Activity.create restored=false → Fragment.create count=0 → Fragment.createView` 순으로 남았다.
- 같은 파일에서 일반 셸은 `Permission denied`, 앱 권한으로 실행한 `run-as`는 `RuntimeLab`을 출력했다. 앱은 시작마다 이 파일을 다시 쓴다.
- ‘12 + 입력’을 한 번 누른 상태에서 홈으로 나갔다가 복귀했더니 PID 4011이 유지됐다. 앱이 충분히 내려가기 전 시도한 `am kill` 뒤에도 PID가 남았다. 이 경우는 교체로 세지 않았다.
- 다시 홈으로 나간 뒤 `Fragment.save count=1`을 확인했다. `dumpsys activity processes org.androidatlas.runtime`의 `curProcState`가 2에서 15로 바뀐 뒤 아래 순서를 실행했다. 이 숫자는 관찰한 버전의 내부 값이고 다른 기기의 판정 기준은 아니다.

```sh
adb shell am kill org.androidatlas.runtime
adb shell pidof org.androidatlas.runtime
adb shell am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -f 0x10200000 -n org.androidatlas.runtime/.MainActivity
adb shell pidof org.androidatlas.runtime
adb exec-out uiautomator dump /dev/tty
```

첫 `pidof`에서 PID가 사라진 것을 확인한 뒤 복귀했다. 새 PID는 5075, 앱 UID는 10237로 유지됐다. `Application.create → Fragment.create count=1 → Activity.create restored=true` 순으로 나타났다. 두 경로 모두 UI 계층에서 `Compose 12 + (1)`과 `View 12 + (1)`을 읽었다. 메모리 압박에 의한 종료는 재현하지 않았다.

## #30 · 탭과 시스템 호출

SDK Build Tools 36.1.0의 `dexdump -l plain`으로 디버그 APK에서 `Lorg/androidatlas/runtime/InputFragment;`와 `acceptInput`을 확인했다. 실행 중 JIT·AOT 사용 비율이나 GC 소요 시간은 측정하지 않았다.

다른 추적 세션이 없는 연습 기기에서 `adb shell atrace --list_categories`에 `binder_driver`가 있으면 아래 명령으로 구간을 연다. ‘12 + 입력’을 한 번 눌러 `return`까지 남긴 뒤 두 번째 명령으로 닫는다. 추적은 시스템의 다른 활동도 담을 수 있어 원본 로그를 공개본에 넣지 않았다.

```sh
adb shell atrace --async_start -b 8192 -a org.androidatlas.runtime binder_driver
adb shell atrace --async_stop -a org.androidatlas.runtime binder_driver
```

기기 조작에서 PID 4011의 메인 스레드에 `tap #1`(86504), `posted #1`(86513), `view.update 12 + (1)`(86634), `call #1`(86820), `return #1 importance=100`(86843)이 남았다. 괄호는 `uptimeMillis` 값이다. 계측 테스트에서는 `view.update`가 `return` 뒤에 왔다. 두 기록의 시간 차이는 성능 비교에 쓰지 않았다.

| 추적 시각(초) | 스레드 | 관찰 |
| --- | --- | --- |
| 86.820282 | 4011 | `Lab.runningProcesses` 시작 |
| 86.838851 | 4011 | `transaction=195085 dest_proc=683 reply=0` |
| 86.838862 | 1877 | 시스템에서 195085 수신 |
| 86.840509 | 1877 | `transaction=195087 dest_proc=4011 dest_thread=4011 reply=1` |
| 86.840514 | 4011 | 195087 수신 |
| 86.842419 | 4011 | 앱 구간 종료 |

요청과 응답의 버퍼 크기 기록은 각각 76, 192바이트였다. 개별 Parcel 필드나 다른 앱의 내용은 해석하지 않았다.

## #31 · 같은 화면에서 두 UI 읽기

| 검사 방법 | 생성과 해제 기록 | 표시 결과 |
| --- | --- | --- |
| 계측 `reopenThenTapOnce` | Fragment `cf7d9f4` 유지, ComposeView 표시 111247185 → 265767332. 사이에 `view.release`, `compose.dispose`, `Fragment.destroyView`, `Fragment.createView`, `view.factory`가 차례로 찍혔다. | 양쪽 모두 0 → 1 → 1 → 2회. 다시 연 뒤 한 번 누르면 `tap #2` 한 건이었다. |
| 계측 `restoreAfterRecreation` | PID 5797 유지, Fragment `4bbc671` → `d28f902`, `count=1` 복원 | Compose 의미 정보와 Espresso 매처 양쪽에서 `12 + (1)` |
| 기기 회전 | 복귀한 PID 5075 유지, Fragment `999c541` → `b7b1fdd`, `Activity.create restored=true` | 가로 방향의 UI 계층에 두 줄 모두 `12 + (1)` |
| 외부 ADB로 프로세스 교체 | 위 #29의 PID 4011 → 5075 | 같은 문자열 두 개를 UI 계층에서 확인 |

회전은 에뮬레이터에서 `wm user-rotation lock 1`로 가로 방향으로 바꾸고 확인한 뒤 세로 방향과 기존 `free` 설정을 복원했다. 프로세스 교체는 기존 계측 러너와 함께 종료될 수 있어 앱 바깥에서 진행했다.
