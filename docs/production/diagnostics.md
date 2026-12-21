<!-- Author: 정준영 · Created: 2026-12-21 -->

# 화면 수명과 모의 배포 검증

## ScreenProbe 실행 조건

2026-12-21에 [labs/diagnostics](../../labs/diagnostics)의 입력 11개를 외장 사본과 대조했다. 폴더에서 `./`로 시작하는 파일 경로를 C 로케일로 정렬해 각 파일의 `shasum -a256` 결과를 한 줄씩 모은 목록의 SHA-256은 `90594113bba56473d2d83d6ddacb3d95474ac2c6902439319cf0e82020109c54`다.

JBR 21.0.10, Gradle 9.5.0, AGP 9.3.3에서 `:app:assembleDebug` 성공. APK의 SHA-256은 `fc4d2f4251bf1c8147ab7c2d715e16e3ceed83e810bd6918134fc2cfe06493c6`이다. Android 16, API 36, arm64-v8a 에뮬레이터 한 대(1080 × 2400, 글꼴 배율 1.0)에 `org.androidatlas.probe` 1.0(1)을 설치해 `DEBUGGABLE` 플래그를 확인했다.

앱을 중지하고 새로 실행한 직후 `am profile start --sampling 1000`으로 샘플링하고 약 2초 뒤 중지했다. ART 메서드 프로파일의 `elapsed-time-usec`는 2,022,248이었다. 이 값은 표본 수집 구간이다. 앱 시작 시간이나 CPU 실행 시간으로 해석하지 않는다.

### 닫힌 화면을 누가 보관하는가

같은 프로세스에서 각 버튼을 한 번씩 눌렀다. 상세 화면을 다섯 번 열고 닫을 때까지 기다린 뒤 `dumpsys meminfo`, `am dumpheap -g` 순서로 기록했다. 첫 명령의 PSS와 Activity 수는 GC 요청 전, 뒤의 세 열은 GC 요청 후 힙 파일에서 읽은 값이다.

| 시점 | Java Heap PSS(KB) | Activities | 상세 인스턴스 | 정적 배열의 참조 | preview 바이트 합 |
| --- | ---: | ---: | ---: | ---: | ---: |
| 실행 직후 | 9,508 | 1 | 0 | 0 | 0 |
| 참조 유지 5회 | 12,436 | 6 | 5 | 5 | 5,242,880 |
| 참조 해제 5회 | 12,864 | 6 | 0 | 0 | 0 |

두 경로 모두 [MainActivity](../../labs/diagnostics/app/src/main/java/org/androidatlas/probe/MainActivity.java)의 `startCycle`에서 이전 배열을 비운다. [DetailActivity](../../labs/diagnostics/app/src/main/java/org/androidatlas/probe/DetailActivity.java)의 `kept[index] = this`만 선택적으로 실행한다. [ReadHeap.java](../../labs/diagnostics/ReadHeap.java)가 클래스의 `kept` 배열 → 상세 인스턴스 → `preview`를 따라간 결과를 위 표에 적었다. 힙 덤프에는 앱 데이터가 들어갈 수 있어 저장소에는 넣지 않았다.

재현하려면 기기 한 대를 연결하고 자신의 실험용 출력 폴더에서 다음 명령을 실행한다. 첫 번째 파일은 시작 화면에서 얻는다. 나머지는 각각 다섯 번 닫은 뒤 파일 이름을 `keep`과 `release`로 바꿔 얻는다.

```sh
adb shell dumpsys meminfo org.androidatlas.probe
adb shell am dumpheap -g org.androidatlas.probe /data/local/tmp/atlas-baseline.hprof
adb pull /data/local/tmp/atlas-baseline.hprof baseline.hprof
adb shell rm /data/local/tmp/atlas-baseline.hprof
```

Android Studio에 딸린 Shark 2.14와 Kotlin 표준 라이브러리를 사용했다. macOS에서 `ReadHeap.java`를 실험 폴더로 복사한 뒤 JDK 21로 아래와 같이 확인한다. 설치한 버전에 해당 라이브러리가 없으면 [Profiler에서 직접 덤프](https://developer.android.com/studio/profile/capture-heap-dump)를 열어 같은 참조를 찾는다.

```sh
lib="/Applications/Android Studio.app/Contents/plugins/android/lib"
cpHeap="$lib/*:$lib/../../kotlin/kotlinc/lib/kotlin-stdlib.jar:."
javac -proc:none -cp "$cpHeap" ReadHeap.java
java -cp "$cpHeap" ReadHeap baseline.hprof keep.hprof release.hprof
```

### 메인 큐의 대기

`adb shell atrace --async_start -b 8192 -a org.androidatlas.probe view sched`를 실행했다. 메인 대기, 작업 스레드 대기 순서로 한 번씩 누르고 `--async_start`를 `--async_stop`으로 바꿔 기록을 얻었다. `ScreenProbe` 로그에서 메인 스택과 큐 지연을 대조했다.

| 대기 위치 | ProbeWait 시작~종료(초) | 메인 스택 표본 | queueMs |
| --- | --- | --- | ---: |
| 메인 | 536.936553~537.536922 | `MainActivity.waitForResult` → `SystemClock.sleep` | 614 |
| LoadWorker | 537.979834~538.580058 | `MessageQueue.nativePollOnce` | 13 |

약 600 ms의 같은 대기 위치를 바꿨을 때 기록 작업이 메인 큐에서 먼저 실행되는지 확인했다. 실기기, Android Studio Profiler 창 조작, 출시 빌드 성능과 ANR은 확인하지 않았다. 이 수치로 P06, P10, P13 앱에 동일한 장애가 있다고 판단할 수 없다.

## P13 모의 내부 테스트

실제 완성본은 앱 버전 코드 1이다. [완성본 검증 기록](p13-result.md)의 두 APK 권한과 북마크 재현 결과를 [매니페스트](../../book/practice/p13/solution/app/src/main/AndroidManifest.xml), [로컬 영상](../../book/practice/p13/solution/app/src/main/java/org/androidatlas/learning/LecturePlayer.kt), [질문 시뮬레이션](../../book/practice/p13/solution/app/src/main/java/org/androidatlas/learning/QuestionStream.kt), [복습 목록](../../book/practice/p13/solution/app/src/main/java/org/androidatlas/learning/NotePanel.kt)에 대조했다. 이전 APK의 검사 결과를 사용했다. 이번에는 P13을 재설치하지 않았다.

저장소 루트에서 `python3 -B labs/diagnostics/gate.py`에 다음 인자를 붙여 실행했다. [판정 코드](../../labs/diagnostics/gate.py)는 고정한 모의 기록과 P13 소스 매니페스트의 권한 변경을 검사한다. 신규 SDK의 권한 병합이나 실제 앱의 UI 동작을 검사하지 않는다.

| 인자 | 결과 | 종료 코드 |
| --- | --- | ---: |
| `--version 101` | HOLD, BOOKMARK_IN_B와 RETURN_TO_A 실패 | 1 |
| `--version 102` | PASS, B의 목록에 A 30000 key2 표시 및 A 30000 복귀 기록 | 0 |
| `--check` | 101 보류, 102 통과, 기록 누락 보류 판정을 모두 확인 | 0 |

[Pages 워크플로](../../.github/workflows/pages.yml)는 교재를 빌드하기 전에 마지막 명령을 실행한다. 이 기록은 로컬에서 명령을 실행한 결과다. Play Console에서의 내부 트랙 구성, 서명과 앱 제출, 테스터 초대는 실행하지 않았다.
