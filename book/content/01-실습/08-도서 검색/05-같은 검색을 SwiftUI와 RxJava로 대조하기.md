---
# Author: JunyoungJung · Created: 2026-12-17
id: p07-5
title: 같은 검색을 SwiftUI와 RxJava로 대조하기
summary: SwiftUI와 Compose에서 같은 판본이 남는지 확인하고 Compose의 요청 처리만 바꿔 취소와 재시도를 비교합니다.
prerequisites: [v09-5]
---

초판이 다시 나타났습니다. 화면을 SwiftUI에서 Compose로 옮긴 탓일까요? 통신을 코루틴에서 RxJava로 바꿔서일까요? 둘을 한꺼번에 바꾸면 원인을 짚기 어렵습니다. 먼저 같은 두 응답을 각 화면에서 읽어 보고, Android에서는 검색창과 목록을 그대로 둔 채 요청을 처리하는 코드만 바꿔 봅시다.

## 같은 서버에서 초판과 개정판 받기

[4단계 독립 과제](#book/p07-4)를 마친 프로젝트가 출발점입니다. 중간부터 시작한다면 1단계의 **시작 코드**와 **완성 코드**를 서로 다른 폴더에 풉니다. 시작 코드에서 다음과 같이 4단계를 복원하세요.

1. 완성 코드의 `checkpoints/p07-2/Catalog.kt`와 `checkpoints/p07-4`의 `Controls.kt`, `MainActivity.kt`, `SearchModel.kt`를 시작 코드의 `app/src/main/java/org/androidatlas/books`에 복사합니다. 같은 이름의 파일은 교체합니다.
2. `checkpoints/p07-4/RequestsTest.kt`를 `app/src/test/java/org/androidatlas/books`에 넣고 `app/build.gradle.kts`의 `dependencies` 안에 `testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")`를 추가합니다. Sync Now를 누릅니다.
3. 완성 코드의 `server/responses.json`으로 시작 코드의 같은 파일을 교체합니다. Kotlin 첫 요청은 3000밀리초, 다음은 450밀리초입니다. A는 3000밀리초, B는 300밀리초입니다.

터미널에서 작업 중인 Android 프로젝트의 `BookSearch`로 이동해 `python3 server/books.py`를 실행하세요. **구현을 바꿀 때마다** Ctrl+C로 이 서버를 멈췄다가 같은 명령으로 다시 켭니다. 앱도 Stop 후 Run으로 처음부터 엽니다. 서버를 켜 둔 채 앱만 다시 열면 요청 번호는 1부터 시작해도 서버는 이미 두 번째 판본을 고를 수 있습니다.

Android 에뮬레이터에서 Kotlin을 그대로 두고 **검색**을 누르세요. 터미널에 `요청 #1 'Kotlin' (1) 3000ms`가 찍히면 약 1초 뒤 다시 **검색**을 누릅니다. ‘개정판’이 보이면 거기서 멈추지 말고 3초를 더 기다리세요.

![코루틴을 쓰는 Compose에서 요청 2의 개정판과 함께 읽는 코루틴 아래에 응답 1 제외가 남아 있다](../../../assets/p07-coroutine.jpg)

SwiftUI 비교 앱은 완성 코드의 `iOS/BookSearch.xcodeproj`를 Xcode로 엽니다. 서버를 다시 시작하고 **BookSearch** 스킴에서 iOS 17 이상의 iPhone 시뮬레이터를 선택해 Run을 누르세요. Android에서 하던 대로 Kotlin을 두 번 검색합니다. Android 에뮬레이터는 `10.0.2.2`, iPhone 시뮬레이터는 `127.0.0.1`로 Mac의 같은 18075번 포트에 접속합니다.

![SwiftUI에서도 개정판과 함께 읽는 코루틴이 남고 최근 기록의 마지막 두 줄은 응답 2 표시와 응답 1 제외다](../../../assets/p07-swift.jpg)

SwiftUI의 `BookSearchApp.swift`에서 `Task` 안의 `URLSession.shared.data(from:)`가 끝난 뒤 호출하는 부분입니다.

:::code
file: practice/p07/solution/iOS/SwiftUI/BookSearchApp.swift
start: 'private func finish('
end: 'record("\(event) #\(number) 표시")'
:::

화면에 남아 있는 번호가 2인데 1번이 돌아오면 `guard`에서 빠져나갑니다. 2번을 직접 취소했을 때는 번호가 같아도 이미 `phase`가 `.cancelled`여서 통과할 수 없습니다. 앞 단계의 `SearchModel`도 `search`에서 돌아온 직후 `screen.id == id && screen.loading`을 확인했습니다.

## Compose 화면은 두고 요청만 교체하기

작업 중인 Android 프로젝트로 돌아옵니다. `app/build.gradle.kts`의 `dependencies {` 바로 아래에 세 줄을 넣고 다시 동기화하세요.

:::code
file: practice/p07/solution/app/build.gradle.kts
start: 'implementation("com.squareup.retrofit2:adapter-rxjava3'
end: 'implementation("io.reactivex.rxjava3:rxandroid'
:::

이제 두 구현이 HTTP 응답을 같은 규칙으로 읽게 합시다. `Catalog.kt`의 `search`에서 마지막 `catch`가 끝나는 중괄호와 `if (!response.isSuccessful)` 사이에 아래 코드를 끼웁니다. 기존 함수 끝의 중괄호가 새 `decode`를 닫습니다.

:::code
file: practice/p07/solution/app/src/main/java/org/androidatlas/books/Catalog.kt
start: 'return decode(response)'
end: 'fun decode(response: Response<Page>): Outcome {'
:::

같은 폴더에 **RxSearchModel.kt**를 만듭니다. `RxCatalog.get`은 요청 한 번의 응답을 `Single`로 돌려줍니다. `pending`은 아직 끝나지 않은 구독을 번호로 찾는 곳입니다. 새 검색을 해도 이전 구독을 지우지 않는 점에 주목하세요.

:::code
file: practice/p07/solution/app/src/main/java/org/androidatlas/books/RxSearchModel.kt
:::

마지막으로 `MainActivity.kt`의 `private val model by viewModels<SearchModel>()`에서 타입만 바꾸세요. 완성 코드에는 이 변경이 들어 있습니다.

```kotlin
private val model by viewModels<RxSearchModel>()
```

`SearchScreen`이 받는 상태와 세 함수는 같습니다. 서버와 앱을 다시 시작하고 Kotlin을 두 번 검색하세요. 이제 `finish`의 `val screen = current.value`에 중단점을 걸면 두 번째 응답을 표시할 때와 첫 번째 응답을 제외할 때의 번호를 비교할 수 있습니다.

![RxJava를 연결한 같은 Compose 화면에 개정판이 보이고 늦은 1번 응답이 제외됐다](../../../assets/p07-rx.jpg)

| 서버 로그 순서 | Compose와 코루틴 | SwiftUI와 Task | Compose와 RxJava |
|---|---|---|---|
| 요청 #1 Kotlin · 3000ms | #1 대기 | #1 대기 | #1 대기 |
| 요청 #2 Kotlin · 450ms | #2 대기 | #2 대기 | #2 대기 |
| 응답 #2 개정판 | #2 표시 | #2 표시 | #2 표시 |
| 응답 #1 초판 | #1 제외, 개정판 유지 | #1 제외, 개정판 유지 | #1 제외, 개정판 유지 |

첫 줄부터 개정판이 나왔다면 서버의 `(1)` 표시를 확인하세요. #1 표시가 먼저 남았다면 두 번째 검색이 늦었습니다. 서버와 앱을 다시 시작하고 첫 요청이 찍힌 뒤 #1 응답이 오기 전에 두 번째를 누르세요.

## 취소한 A와 뒤늦게 온 A

세 구현에서 각각 Kotlin 두 번에 이어 다음을 해 보세요. Android에서 코루틴으로 돌아갈 때는 `viewModels<SearchModel>()`로 되돌리고 다시 Run을 누릅니다.

1. **A → 검색 → 취소**를 누릅니다. 취소 버튼은 대기 중에만 보이니 3초 안에 누르세요.
2. 입력란만 **B**로 바꾸고 **A 재시도**를 누릅니다. 어떤 책이 보여야 할까요?
3. ‘Android 첫걸음’이 보이면 **A → 검색**을 누릅니다. 이번에는 취소하지 않고 서버 접수 약 1초 뒤 **B → 검색**을 누릅니다.

![검색어 입력란은 B인데 취소 번호 3과 재시도 번호 4의 검색어는 모두 A이고 Android 첫걸음이 보인다](../../../assets/p07-rx-retry.jpg)

| 조작 | 요청 기록 | 화면에서 확인할 것 |
|---|---|---|
| A를 취소 | #3 A 접수 | 취소 #3, A 재시도 |
| 입력만 B로 바꾸고 재시도 | 새 번호 #4 A 접수 | 요청 #4 · A, Android 첫걸음 |
| A 다음 B를 검색 | #5 A와 #6 B 접수, #6 먼저 응답 | 반응형 UI, 응답 #6 표시 |
| A도 완료 | #5 응답 | 응답 #5 제외, 반응형 UI 유지 |

코루틴에서는 `latest?.cancel()`, RxJava에서는 `pending.remove(request.id)?.dispose()`, Swift에서는 `pending.removeValue(forKey: id)?.cancel()`을 호출합니다. 모두 **누른 순간** 취소를 기록하고 재시도에는 저장해 둔 A를 씁니다. 서버가 이미 #3을 접수했으므로 취소 뒤에도 응답을 쓰려 하거나 연결이 끊긴 기록을 남길 수 있습니다. #5는 취소하지 않았으니 응답이 앱까지 옵니다. 여기서 목록을 지킨 곳은 세 구현 모두 응답을 받은 뒤의 번호 검사입니다.

A가 먼저 표시됐다면 B가 서버에 접수된 시각부터 확인하세요. A가 도착한 뒤에야 B가 출발했다면 두 요청이 겹치지 않았습니다. 두 건 모두 통신 실패라면 서버가 계속 실행 중인지 확인하고, 터미널에 두 응답이 찍히는 회차로 다시 비교하세요.

## 기다리지 않고 비교하기

`RequestsTest.kt` 옆에 `RxRequestsTest.kt`를 만들고 아래 파일을 넣으세요. 클래스 옆 실행 버튼으로 세 검사를 실행합니다. 첫 검사는 가상 시계를 800밀리초만큼 옮겨 두 번째 요청을 보내고 처음부터 3초가 됐을 때 목록과 기록을 읽습니다.

:::code
file: practice/p07/solution/app/src/test/java/org/androidatlas/books/RxRequestsTest.kt
:::

[구독을 어디서 끝낼지](#book/v09-5) 읽고 두 번째 검사의 `stopped`와 첫 번째 검사의 ‘응답 #1 제외’를 비교해 보세요. 취소한 요청에서는 구독이 끝나야 하고, 순서를 뒤집는 실험에서는 두 응답 모두 도착해야 합니다. **대기 중인 최신 요청의 결과만 목록을 바꾼다**는 규칙은 검색어와 도구를 바꿔도 같습니다.

## 검색어를 바꿀 때 중단점과 기록 대조하기

[4단계에서 A와 B를 검색한 화면](#book/p07-4)을 떠올려 보세요. 이 절의 두 번째 영상은 같은 입력을 완성본의 코루틴 검사에서 다시 실행한 결과입니다. 서버에 접속하는 대신 가짜 `Catalog`의 시계를 움직이므로 중단점에서 천천히 살펴봐도 응답 순서가 바뀌지 않습니다.

완성본의 `RequestsTest.kt`에서 `lateAIsDeliveredButDoesNotReplaceB`를 찾으세요. `SearchModel.submit`에서 `current.value = SearchState(...)` 줄과 테스트의 `assertEquals(listOf(2, 1), arrivals)` 줄에 중단점을 겁니다. 이 검사만 Debug로 실행하고 중단될 때마다 값을 적은 뒤 Resume을 누르세요.

| 어디서 멈췄나요? | JVM 검사에서 읽을 값 | 4단계의 실제 HTTP 실행과 대조 |
|---|---|---|
| 첫 번째 `submit` | `query`는 A, `id`는 1 | 서버가 #1 A를 접수했습니다. |
| 두 번째 `submit` | `query`는 B, `id`는 2 | 서버가 #2 B를 접수했습니다. |
| 두 응답을 받은 뒤 | `arrivals`는 [2, 1], `model.state.value.events`는 ‘응답 #2 표시, 응답 #1 제외’로 끝납니다. | B 다음 A가 응답했고 화면에는 B의 ‘반응형 UI’만 남았습니다. |

영상은 JDK 디버거인 JDB에서 읽은 세 번의 출력입니다. 마지막 중단점에 먼저 닿는다면 `RxSearchModel`에 걸었던 중단점과 구별해 보세요. 이 검사는 `SearchModel`을 직접 만듭니다.

> 2026년 12월 17일 macOS에서 Android 36.1 에뮬레이터와 Xcode 27.2의 iPhone 17 시뮬레이터(iOS 27.2)로 확인했습니다. SwiftUI 자동 검사는 서버를 새로 켠 뒤 Xcode에서 **Product → Test**로 실행하세요. 취소 검사와 판본 검사는 앱을 따로 열어 각자 1번부터 시작합니다.
