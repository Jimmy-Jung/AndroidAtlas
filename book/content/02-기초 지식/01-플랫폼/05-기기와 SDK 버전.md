---
# Author: 정준영 · Created: 2026-12-21
id: v01-5
title: API 36.1로 빌드한 앱을 API 35에 설치해도 될까요?
summary: SDK 숫자 네 개를 빌드하는 순간, 설치하는 순간, 실행하는 순간에 나누어 읽습니다.
applications: [p00-1, p00-2]
related: [v01-3, v02-3]
---

Hello Android의 빌드에 쓰는 SDK는 36.1입니다. 매번 이 앱을 시험하던 가상 기기가 보이지 않아 API 35인 기기를 골랐습니다. 앱을 빌드하려면 먼저 프로젝트의 숫자를 35로 낮춰야 할까요?

Xcode에서 Base SDK와 Deployment Target을 다르게 설정했다면 최신 SDK로 컴파일한 앱을 더 오래된 OS에서 실행해 봤을 겁니다. Android에서도 비슷한 두 숫자가 있습니다. 그런데 앱 설정을 열어 보면 숫자가 하나 더 나옵니다.

## 앱이 정한 세 숫자와 기기에서 읽을 숫자

[첫 프로젝트](#book/p00-2)의 완성 코드에서 `app/build.gradle.kts`를 엽니다. `compileSdk`의 중괄호 안쪽부터 읽고 `defaultConfig`로 내려가세요.

:::code
file: practice/p00/solution/app/build.gradle.kts
start: 'compileSdk {'
end: 'targetSdk = 36'
:::

| 확인할 곳 | 값 | 어떤 질문에 답할까요? |
|---|---|---|
| `compileSdk` | 36.1 | 컴파일러가 어느 플랫폼의 API 선언까지 볼 수 있나요? |
| `minSdk` | 24 | 기기가 앱의 최소 API 조건을 충족하나요? |
| `targetSdk` | 36 | 새 OS의 동작 변경 중 대상 버전에 따라 적용되는 규칙은 어느 기준을 따르나요? |
| Device Manager의 실행 기기 | 예를 들어 35 | 실제로 어느 버전의 시스템에서 코드가 실행되나요? |

`release(36)` 안의 `minorApiLevel = 1`까지 합쳐 36.1입니다. Mac의 [SDK Manager](#book/p00-1)에 이 플랫폼이 있으면 API 35 기기를 선택해도 그 플랫폼으로 빌드합니다. 기기에서는 35가 24 이상이므로 최소 API 조건을 통과합니다. CPU 종류, 서명, 여유 공간 같은 다른 설치 조건은 별도로 확인해야 합니다.

`targetSdk`를 보면서 36보다 낮은 기기에는 앱이 설치되지 않을 것이라고 예상했다면, 이 값이 쓰이는 순간을 바꿔 보세요. 예를 들어 Android 13부터 알림 권한을 요청하는 대화상자를 언제 띄울 수 있는지는 앱이 API 33 이상을 대상으로 하는지에 따라 달라집니다. 이때는 기기 OS와 앱의 대상 버전을 함께 읽습니다. 인사말 앱에 알림 권한을 추가할 필요는 없습니다.

## 빌드와 설치가 끝난 다음에도 남는 문제

기기에서 아직 제공하지 않는 API를 호출하면 어떻게 될까요? `MainActivity.onCreate`에서 `super.onCreate` 바로 아래에 다음 두 줄을 추가해 봅니다. Android 11에서 추가된 `getCurrentWindowMetrics()`를 Kotlin 프로퍼티로 읽는 예입니다.

```kotlin
val bounds = windowManager.currentWindowMetrics.bounds
android.util.Log.d("WindowCheck", bounds.toString())
```

편집기의 `currentWindowMetrics`에 커서를 놓고 API 30이 필요하다는 검사 내용을 확인하세요. 이 프로젝트는 API 24부터 설치를 허용합니다. API 35에서는 호출할 수 있어도 24~29에서 같은 줄까지 오면 메서드를 찾지 못할 수 있습니다. 오래된 기기에 직접 오류를 일으킬 필요 없이, 두 줄을 아래 내용으로 교체하세요.

```kotlin
if (android.os.Build.VERSION.SDK_INT >= 30) {
    val bounds = windowManager.currentWindowMetrics.bounds
    android.util.Log.d("WindowCheck", bounds.toString())
} else {
    android.util.Log.d("WindowCheck", "API < 30")
}
```

Swift의 `if #available`로 호출을 감싼 경험을 떠올리세요. 여기서는 기기의 **주 API 수준**을 정수로 확인합니다. `SDK_INT`만으로 36과 36.1까지 구별할 수는 없습니다. 이 예제의 경계는 30이라 주 버전만으로 충분합니다.

실행한 뒤 Logcat에서 `tag:WindowCheck`를 검색하세요. API 35라면 사각형의 좌표가 보이고 API 29라면 아래 분기의 문구가 보여야 합니다. 아무 기록도 없으면 새로 실행한 기기와 프로세스를 선택했는지 보고 Activity를 다시 만드세요. 실험한 코드를 지우고 인사말이 그대로 나오는지 확인합니다.

[SDK와 설치 조건](https://developer.android.com/guide/topics/manifest/uses-sdk-element) · [알림 권한](https://developer.android.com/develop/ui/compose/notifications/notification-permission) · [창 영역 API](https://developer.android.com/reference/android/view/WindowManager#getCurrentWindowMetrics()) · [실행 기기 선택으로 돌아가기](#book/p00-2)
