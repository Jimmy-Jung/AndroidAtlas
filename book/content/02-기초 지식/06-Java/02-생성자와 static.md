---
# Author: 정준영 · Created: 2026-12-21
id: v04-1
title: 어떤 호출에 객체가 필요할까요?
summary: Kotlin에서 Java의 생성자와 static 메서드를 부르고, 원본과 기록이 분리되는 줄을 찾습니다.
applications: [p02-4]
related: [v04-2, v04-3]
---

계산기의 [Java 화면](#book/p02-4)을 여세요. 버튼을 눌렀을 때 `CalculatorKt.press(current, key)`를 호출합니다. `CalculatorKt`로 검색해도 이런 이름의 클래스를 직접 선언한 곳은 없습니다. `Calculator.kt` 최상위의 `press` 함수를 Kotlin 컴파일러가 이 예제에서 Java의 `static` 메서드로 보여 주기 때문입니다.

이번에는 방향을 바꿔 Kotlin에서 Java를 부릅니다. Swift의 타입 메서드를 떠올리면서 두 호출 중 어느 쪽이 **방금 눌렀던 키를 나중에도 보관할 객체**를 만드는지 골라 보세요.

```kotlin
val keys = mutableListOf(1, 2)
val log = KeyLog(keys)
val digit = KeyLog.first(keys)
```

## 두 파일만 열고 시작하기

[키 기록 예제](https://github.com/Jimmy-Jung/AndroidAtlas/tree/main/labs/foundation)는 별도의 연습 프로그램입니다. 계산기 앱에는 추가하지 않아도 됩니다. 저장소를 내려받고 `labs/foundation`에서 `KeyLog.java`와 `Keys.kt`를 나란히 여세요. Java 쪽에서 세 군데를 봅니다.

```java
private final List<Integer> keys;

public KeyLog(List<Integer> keys) {
    this.keys = new ArrayList<>(keys);
}

public static int first(List<? extends Number> input) {
    return input.get(0).intValue();
}
```

- `KeyLog(keys)`는 클래스와 이름이 같고 반환 타입이 없는 생성자를 부릅니다. Java에서 `new KeyLog(keys)`라고 쓰는 자리에 Kotlin은 `new`를 쓰지 않습니다.
- `this.keys`는 지금 만드는 객체의 필드입니다. 생성자의 매개변수 `keys`와 이름이 같아 `this`로 구분합니다. `new ArrayList<>(keys)`가 입력 목록의 원소를 새 목록에 복사합니다.
- `KeyLog.first(keys)`는 클래스에 속한 `static` 메서드입니다. 특정 기록 객체의 필드를 읽지 않고 매번 건넨 목록의 첫 숫자를 정수로 바꿉니다. 빈 목록이면 `get(0)`에서 실패하니 먼저 두 숫자가 있을 때 실행하세요.

Swift의 정수 배열을 대입하면 이후 한쪽을 바꿔도 다른 쪽에서 같은 변화가 나타나지 않습니다. 여기서는 **목록을 새로 만든 줄**이 중요합니다. `final`은 필드에 다른 목록을 다시 대입하지 못하게 합니다. 목록의 내용을 얼리지는 않습니다.

## 한 번 실행하고, 막힌 줄을 읽어 보세요

Mac에서 JDK 21의 `java`, `javac`, `javap`와 Kotlin/JVM 명령줄 컴파일러를 준비합니다. 검증한 Kotlin 버전은 2.3.10입니다. Terminal에서 `labs/foundation`으로 이동한 뒤 실행합니다. 아래 경로는 Android Studio에 들어 있는 `kotlinc`를 쓸 때의 예입니다. 다른 설치본을 쓴다면 `bin/kotlinc`와 `lib/kotlin-stdlib.jar`가 들어 있는 상위 폴더를 지정하세요.

```sh
export KOTLIN_HOME="/Applications/Android Studio.app/Contents/plugins/Kotlin/kotlinc"
export OUTPUT_DIR="$HOME/AndroidAtlas-check/foundation"
bash check.sh
```

첫 실행에서 `source=[1, 2] output=[1, 2, 3]`을 찾으세요. 정상 프로그램 실행 뒤에는 일부러 컴파일이 되지 않는 코드를 따로 검사합니다. 마지막에 ‘Java와 Kotlin의 의도한 컴파일 오류 5개 확인’이 보이면 그 다섯 곳이 예상대로 거절됐습니다. 이 문구 전에 멈췄다면 컴파일러 경로와 출력 폴더의 `reject-kotlin.log`, `reject-java.log`를 확인하세요.

`rejection/Reject.kt`의 `println(log.keys)`가 그중 하나입니다. Java의 `private` 필드는 Kotlin 호출부에서도 보이지 않습니다. 여기서는 `log.use { println(it.read()) }`로 공개 메서드를 부르면 됩니다. `read`의 결과는 목록을 문자열로 표현한 값입니다. 출력한 사람이 원래 필드에 숫자를 추가할 수는 없습니다.

**선택 실험**으로 `main`의 `val keys` 바로 아래에 다음 코드를 넣어 보세요.

```kotlin
KeyLog(keys).use { saved ->
    keys[0] = 9
    println("saved=${saved.read()} now=${KeyLog.first(keys)}")
    keys[0] = 1
}
```

`saved=[1, 2] now=9`가 예상됩니다. 마지막 대입을 빼면 뒤에 있는 검사도 다른 입력을 받습니다. 한 줄을 비교한 뒤 실험 코드를 지우고 다시 실행해 처음 결과로 돌아오세요.

[Java의 클래스 멤버](https://docs.oracle.com/javase/tutorial/java/javaOO/classvars.html) · [접근 범위](https://docs.oracle.com/javase/tutorial/java/javaOO/accesscontrol.html) · [Java에서 Kotlin 호출하기](https://kotlinlang.org/docs/java-to-kotlin-interop.html) · [다섯 계산기 비교로 돌아가기](#book/p02-4)
