<!-- Author: 정준영 · Created: 2026-12-21 -->

# 첫 실행과 JVM 호출 검증

[Hello Android 완성본](../../book/practice/p00/solution/) · [키 기록 예제](../../labs/foundation/) · [계산기 완성본](../../book/practice/p02/solution/)

## #26 · 진입점과 빌드 조건

[첫 앱 검수 기록](p00-result.md)에 남긴 디버그 실행 환경은 Android 16 에뮬레이터(API 36.1, arm64-v8a)다. P00 완성본의 `AndroidManifest.xml`에서 `MAIN`과 `LAUNCHER`는 `.MainActivity`에 함께 선언되어 있다. 앱 모듈의 네임스페이스는 `org.androidatlas.hello`이며 `compileSdk` 36.1, `minSdk` 24, `targetSdk` 36을 사용한다.

이번 확인에서 Studio의 **Shift + F6**으로 작업 사본의 `Greeting`을 `Welcome`으로 바꾸고 **Rename Previews** 창이 뜨는 것을 확인했다. 저장한 `MainActivity.kt`에서 34행의 선언과 23행·45행의 두 호출이 바뀌었다. 24행의 `AndroidAtlas`와 45행의 `Preview` 인자는 그대로였다. 배포한 완성본의 함수 이름은 원래의 `Greeting`이다.

**관찰 범위** — 두 호출부를 디스크의 소스에서 확인했다. Find Usages의 결과 창, Layout Inspector의 구성 트리와 Profiler의 같은 프로세스 연결은 확인하지 않았다. 원고의 API 35·29 분기는 독자 실험용 예상 결과다. [학습 앱 검수 기록](p13-result.md)의 서명 검사는 debug APK 통과, release APK 미서명, release AAB 미서명으로 구분했다. 새 키를 사용하거나 스토어에 제출하지 않았다.

## #27 · 읽기와 쓰기

Mac의 JBR 21.0.10과 Kotlin/JVM 2.3.10으로 [check.sh](../../labs/foundation/check.sh)를 실행했다. JDK 도구를 PATH에 두고 `KOTLIN_HOME`에 Kotlin 컴파일러의 설치 폴더, `OUTPUT_DIR`에 결과를 저장할 전용 폴더를 지정한다. 원본과 결과 폴더를 분리하고 저장소 루트에서 다음 명령을 실행한다.

```sh
bash labs/foundation/check.sh
```

Java는 `--release 17`, Kotlin은 `-jvm-target 17`로 컴파일했다. 정상 프로그램과 두 언어의 거절 검사를 합친 종료 코드는 0이었다. `before first access` 다음에 `read first`가 한 번 나왔고 `first=1, again=1`, `source=[1, 2] output=[1, 2, 3]`, `integers=2`를 확인했다. V04.1의 선택 실험을 적용한 별도 사본도 컴파일해 `saved=[1, 2] now=9`를 확인했다.

| 거절한 줄 | 컴파일러에서 확인한 이유 |
|---|---|
| `Reject.kt` 5 | `MutableList<Int>`를 `MutableList<Number>`에 전달할 수 없다. |
| `Reject.kt` 6 | `MutableList<String>`은 Java가 정수를 넣을 수 있는 출력 목록이 아니다. |
| `Reject.kt` 8 | `KeyLog.keys`가 `private`이다. |
| `Reject.kt` 9 | 지워진 `List<Int>` 타입을 `is`로 검사할 수 없다. |
| `Reject.java` 6 | `double`을 `? extends Number`에 대응하는 미확정 타입으로 바꿀 수 없다. |

두 거절 파일은 독립적인 실패 예제다. 일반 소스와 합쳐 빌드하지 않는다. `javap -c -p -s`의 `bytecode.txt`에서 `replay`의 서술자는 `(Ljava/util/List;Ljava/util/List;)V`였고, `main`에서 `countKeys<Int>`를 펼친 자리에 `instanceof java/lang/Integer`가 있었다.

## #28 · 플랫폼 타입과 종료 경로

같은 실행에서 다음 결과를 관찰했다. `isClosed`는 연습용 `KeyLog.close`가 바꾼 상태다. 실제 파일 핸들 수를 측정한 것은 아니다.

| 입력과 호출 | `show`에 도달한 인자 | 반환 또는 처리 결과 |
|---|---|---|
| `inspect(listOf(1, 2))` | 문자열 `"[1, 2]"` | `[1, 2] closed=true` |
| `inspect(emptyList())` | `null` | `empty closed=true` |
| `inspect(listOf(-1))` | 호출 전 예외 | `error=broken closed=true` |
| `requireText()`의 `val text: String = source.read()` | 콜백을 거치지 않는 직접 호출 | `required=NullPointerException closed=true` |

`jdb -classpath "$OUTPUT_DIR:$KOTLIN_HOME/lib/kotlin-stdlib.jar" KeysKt`로 실행해 `stop in KeysKt.show`, `run`을 입력했다. 두 번 멈췄고 각각 `where`, `locals`, `cont`로 대조했다. `KeysKt.inspect` → `KeyLog.visit` → `accept` → Kotlin 람다 → `KeysKt.show` 순서로 들어왔다. `text`가 문자열인 경우와 `null`인 경우가 각각 위 표의 첫 두 행이다.

`KeyLog.visit`의 바이트코드에서 `read` 다음에 `Consumer.accept`가 보였다. `requireText`에서는 `KeyLog.read` 반환 직후 `Intrinsics.checkNotNullExpressionValue`를 확인했다. `Key(1)` 두 개의 비교 결과는 `same=false equal=true found=true`였고, 두 해시가 같다는 검사도 통과했다. 이 관찰은 호스트 JVM 실행에 한정한다.
