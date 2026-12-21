---
# Author: 정준영 · Created: 2026-12-21
id: v17-2
title: Kotlin의 두 배열이 C++에 도착하기까지
summary: 좌표 12개를 전달한 뒤 JNI 등록표와 C 함수에서 입력 길이, 반환 코드와 출력 네 칸의 의미를 확인합니다.
applications: [p09-3, p02-2]
related: [v17-1, v17-3, v12-1]
---

[InkBounds](https://github.com/Jimmy-Jung/AndroidAtlas/tree/main/labs/native)를 실행한 뒤 **한 획 지우기**를 누르면 왼쪽 변도 움직일까요? [사진 왼쪽 위](#book/v12-1)에서 잰 x의 최솟값은 해가 가진 184입니다. 지울 획은 돛입니다. 오른쪽과 아래쪽만 줄어듭니다.

```kotlin
private val sun = floatArrayOf(184f, 180f, 226f, 222f, 296f, 140f)
private val sail = floatArrayOf(540f, 395f, 620f, 395f, 620f, 300f)
```

| 넣은 배열 | 상태 | 왼쪽, 위, 오른쪽, 아래 |
| --- | --- | --- |
| `sun + sail` | 0 | 184, 140, 620, 395 |
| `sun` | 0 | 184, 140, 296, 222 |
| 빈 배열 | 1 | 이전 네 칸을 그대로 둡니다. 그릴 사각형은 없습니다. |

## Kotlin의 선언과 등록표를 맞춥니다

Swift에서 C 헤더를 가져오면 함수 이름으로 바로 부르곤 합니다. 여기서 Kotlin은 `Ink.measure`라는 메서드를 부릅니다. 런타임이 관리하는 배열을 C++ 코드에 건네려면 **JNI**라는 인터페이스가 필요합니다. `MainActivity.kt`에서 다음 선언을 찾으세요.

```kotlin
external fun measure(input: FloatArray, output: FloatArray): Int
```

`bridge.cpp`를 열고 아래에서 위로 읽어 봅니다. 라이브러리를 불러올 때 실행되는 `JNI_OnLoad`가 `org/androidatlas/bounds/Ink`를 찾습니다. `RegisterNatives`에 넘긴 표의 한 행에 `measure`, `([F[F)I`, C++ 함수 주소가 있습니다. 괄호 안의 `[F` 두 개가 각각 실수 배열이고 마지막 `I`가 결과 코드입니다. 선언을 바꾼 뒤 앱이 첫 호출 전에 멈췄다면 클래스 경로와 이 세 항목부터 대조합니다.

## 점 여섯 개를 넘길 때 길이는 얼마일까요?

`measure`의 첫 두 매개변수는 현재 스레드의 JNI 환경과 메서드를 호출한 객체입니다. 뒤의 두 인자가 우리가 넘긴 배열입니다. `GetArrayLength`가 센 값은 12입니다. `bounds.h`의 선언은 이렇습니다.

```c
int32_t atlas_bounds(const float *xy, size_t count, float *out);
```

C++로 구현하더라도 `extern "C"`로 이름과 호출 규약을 C 쪽에 맞췄습니다. 배열 길이는 따로 전달하고, 출력할 공간은 호출자가 네 칸 마련합니다. `count`에 6을 넣으면 돛을 읽기 전에 계산이 끝납니다. 한 획만 그렸을 때는 맞고 두 획일 때도 오른쪽이 296이라면 **일곱 번째 성분 540**이 계산에 들어왔는지 먼저 확인하세요.

`bounds.cpp`는 입력을 두 칸씩 읽어 최솟값과 최댓값을 갱신합니다. Kotlin의 `reference`는 같은 좌표를 두 개씩 묶어 각 축의 최솟값과 최댓값을 구합니다. 앱 위쪽의 표는 이 기준값이고, 아래의 초록 선은 네이티브 결과입니다. 둘이 같아야 `verify`의 검사를 통과합니다. 지우기 버튼을 한 번 더 눌러 빈 화면을, 다시 눌러 두 획의 복원을 확인하세요.

[계산기에서 0과 실패를 구별한 것](#book/p02-2)처럼 여기서도 반환 코드부터 읽습니다. [출력 배열만 다시 읽으면 왜 안 되는지](#book/v17-3) 확인해 보세요.

[JNI 등록과 메서드 찾기](https://developer.android.com/ndk/guides/jni-tips) · [JNI 타입 표기](https://docs.oracle.com/en/java/javase/21/docs/specs/jni/types.html) · [선 그리기와 되돌리기로 돌아가기](#book/p09-3)
