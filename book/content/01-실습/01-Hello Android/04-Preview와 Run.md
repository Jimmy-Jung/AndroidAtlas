---
# Author: 정준영 · Created: 2026-12-17 · Updated: 2026-12-18
id: p00-4
title: Preview와 설치한 앱 대조하기
summary: 첫 Run으로 앱을 설치합니다. 미리보기의 인자만 바꾼 다음 기기의 문구를 다시 읽고, 한 번 더 실행해 예상과 대조합니다.
prerequisites: [v08-1]
related: [v02-3]
---

**이 절부터 시작하려면** `MainActivity.kt`에서 앱이 넘기는 값은 `name = "AndroidAtlas"`, 공통 문구는 `"안녕 $name"`, 미리보기 호출은 `Greeting("Android")`인지 확인하세요. 아직 영어로 인사한다면 [1.3절에서 두 줄을 바꾸고](#book/p00-3) 돌아오세요. 완성 코드로 시작했다면 미리보기의 `"Preview"`만 `"Android"`로 되돌리세요.

한쪽에는 Studio 편집기를, 다른 쪽에는 에뮬레이터를 열어 두세요. Studio 안에서 에뮬레이터를 쓰고 있다면 Running Devices 창에서 기기를 볼 수 있습니다. 두 창이 좁으면 번갈아 열어도 좋습니다. 여기서는 **두 번째 Run을 누르기 전**에 기기의 인사말을 한 번 더 읽는 순서가 중요합니다.

## 처음으로 앱 설치하기

Studio 설정에서 [Live Edit](https://developer.android.com/develop/ui/compose/tooling/iterative-development?hl=ko)를 검색합니다. 실행 중인 앱에 Compose 코드의 변경을 반영할 수 있는 기능입니다. 설정이 보이면 원래 값을 적어 두고, 이번 비교에서는 꺼 두세요. 실습을 마치면 원래 값으로 되돌립니다.

촬영 때는 Live Edit 설정을 따로 확인하지 못했습니다. 이번에 고칠 줄은 미리보기에서만 실행되므로 기기 문구가 그대로여도 Live Edit가 켜져 있었는지 알 수 없습니다. 이번 실습에서 확인할 것은 **각 화면에 이름을 넘기는 코드가 어디에 있는가**입니다.

도구 모음에서 실행 구성 `app`과 앞에서 고른 기기를 확인한 뒤 녹색 삼각형 **Run**을 누릅니다. Gradle이 앱을 빌드하고 나면 Studio가 선택한 기기에 앱을 설치하고 실행합니다. 첫 빌드는 필요한 파일을 내려받는 동안 시간이 걸릴 수 있습니다. Build 창에서 실패했다면 첫 오류로 돌아가고, 빌드가 끝났는데 설치가 실패했다면 Run 창의 메시지와 대상 기기부터 확인합니다.

에뮬레이터에 앱이 열리면 위쪽에서 ‘안녕 AndroidAtlas’를 찾으세요. 이 기기를 그대로 둡니다. 잠시 뒤 미리보기에서 다른 이름을 표시할 겁니다.

## 미리보기만 바꾸기

`MainActivity.kt`를 열고 편집기 상단의 Split을 선택하면 코드 옆에서 미리보기를 볼 수 있습니다. 첫 표시를 위해 빌드를 요청하면 Build & Refresh를 누르세요. 아직 `GreetingPreview`에 `"Android"`가 들어 있다면 ‘안녕 Android’가 예상됩니다.

이제 파일 아래쪽의 `Greeting("Android")`를 `Greeting("Preview")`로 바꾸세요. `@Preview`가 붙은 함수 안에서 한 곳만 바꿉니다. 위쪽의 `onCreate`와 이름을 조합하는 `Text`는 그대로 두세요. 완성 코드의 끝은 이렇게 됩니다.

:::code
file: practice/p00/solution/app/src/main/java/org/androidatlas/hello/MainActivity.kt
start: '@Preview('
:::

저장한 뒤 미리보기가 갱신될 때까지 기다립니다. 이전 문구가 남아 있으면 Preview 창에서 새로 고침을 실행합니다. 여기서 앱 전체를 다시 실행하면 고치기 전부터 떠 있던 앱을 관찰할 기회를 놓칩니다.

아래 그림은 Studio의 미리보기 렌더러로 얻은 결과입니다. 촬영 때는 Studio에 연결한 Android CLI로 이 함수의 렌더링을 요청했습니다. 실습에서는 Split에서 같은 문구를 확인하세요.

![GreetingPreview에 넣은 이름이 미리보기에 나타나는 위치](../../../assets/preview.jpg)

이제 에뮬레이터로 돌아갑니다. 조금 전 열어 둔 앱에서는 어느 이름이 보이나요?

![에뮬레이터에서 확인할 실행 앱의 인사말](../../../assets/run.jpg)

## 한 번 더 실행하면 달라질까요?

두 문구가 다른 이유가 기기에 예전 코드가 남아 있어서라면, 최신 코드를 설치했을 때 두 문구가 같아져야 합니다. 이번에는 방금 저장한 코드로 같은 기기에서 Run을 다시 누릅니다. 새로 실행한 앱에도 ‘안녕 AndroidAtlas’가 보이나요?

| 언제 읽었나요? | Studio 미리보기 | 에뮬레이터 |
|---|---|---|
| 첫 실행 후 미리보기를 열었을 때 | 안녕 Android | 안녕 AndroidAtlas |
| 미리보기의 인자만 고쳤을 때 | 안녕 Preview | 안녕 AndroidAtlas |
| 두 번째 Run이 끝났을 때 | 안녕 Preview | 안녕 AndroidAtlas |

표는 코드로 예상한 결과입니다. 두 번째 실행 뒤에도 이름이 다르다면 두 호출이 `Greeting`에 넘긴 값을 찾아보세요. SwiftUI의 `#Preview` 안에서 보기 좋은 예시 데이터를 넣듯이, 여기서도 화면을 요청하는 곳마다 이름을 따로 줄 수 있습니다. `@Preview`가 붙은 함수를 작성해도 앱의 시작 위치는 그대로입니다.

둘 다 ‘안녕 Preview’라면 `onCreate`의 인자나 공통 문자열까지 바꿨는지 확인합니다. 반대로 에뮬레이터에 예전의 영어 인사말이 남았다면 이번 Run이 성공했는지, 선택한 기기와 보고 있는 기기가 같은지, 실행한 앱의 ID가 `org.androidatlas.hello`인지 차례로 살펴보세요.

[같은 함수로 들어오는 두 경로](#book/v08-1) · [Compose 미리보기 안내](https://developer.android.com/develop/ui/compose/tooling/previews?hl=ko) · [실행 중인 이름을 디버거로 읽기](#book/p00-5)
