---
# Author: 정준영 · Created: 2026-12-21
id: v09-1
title: 버튼을 누른 코드가 끝난 뒤 실행되는 일
summary: 탭과 시스템 호출 사이에 Handler가 큐에 넣은 작업을 같은 번호로 추적합니다.
applications: [p07-4]
---

‘12 + 입력’을 누르면 숫자를 올리고 현재 프로세스의 중요도를 조회합니다. 조회를 큐에 넣은 직후와 조회가 끝난 뒤에 각각 로그를 남겼습니다. 어느 줄이 먼저 찍힐까요? Swift에서 `DispatchQueue.main.async`로 작업을 보낸 뒤 바로 다음 줄을 실행해 본 경험이 있다면 먼저 순서를 적어 보세요.

## 메인 스레드에 다시 보내는 이유

[RuntimeLab](https://github.com/Jimmy-Jung/AndroidAtlas/tree/main/labs/runtime)의 `InputFragment`에는 아래 한 줄이 있습니다. `main`은 버튼을 눌렀을 때 실행할 작업의 목적지를 지정합니다.

```kotlin
private val main = Handler(Looper.getMainLooper())
```

`Looper`는 연결된 스레드에서 큐에 들어온 메시지와 작업을 하나씩 꺼내 처리합니다. `Handler`는 그 큐에 작업을 넣고, 차례가 되면 해당 스레드에서 실행하도록 연결합니다. 이 예제는 이미 메인 스레드에서 실행 중인 클릭 콜백 안에서 `main.post`를 호출합니다. 큐는 현재 클릭 처리를 끝낸 뒤에야 새 작업을 실행할 수 있습니다.

디버그 앱에서 ‘12 + 입력’을 한 번 누르세요. Logcat의 `tag:RuntimeLab` 결과에서 먼저 `#1`이 붙은 네 줄을 찾습니다. 사이에 끼어든 화면 갱신까지 함께 보면 다음과 같습니다. 다섯 줄 모두 PID 4011의 메인 스레드에서 찍혔고 첫 숫자는 기기의 가동 시간(밀리초)입니다.

```text
86504  tap #1
86513  posted #1
86634  view.update 12 + (1)
86820  call #1
86843  return #1 importance=100
```

`posted`에서 `call`까지는 큐에 보낸 작업이 실행되기 전까지 기다린 구간입니다. `call`에서 `return`까지는 [시스템에 프로세스 정보를 요청](#book/v05-4)하고 자기 PID를 찾은 구간입니다. 이 두 시간을 합쳐 시스템 서비스가 그만큼 걸렸다고 설명하면 어느 쪽을 고쳐야 할지 알 수 없습니다.

## 항상 같은 순서로 화면이 바뀔까요

계측 테스트에서는 `view.update`가 `return` **뒤에** 찍혔습니다. 두 기록에서 지켜진 순서는 `tap → posted → call → return`입니다. 화면 표시 갱신과 다음 작업 중 무엇이 앞설지를 이 코드에서 고정하지 않았습니다. `view.update`도 실제 화면에 픽셀이 나타난 순간까지 알려 주지는 않습니다.

`#1`이 여러 번 보인다면 PID와 화면을 시작한 시점부터 맞춰 보세요. `post`가 다른 스레드를 만들지는 않으므로 여기서 오래 걸리는 작업을 실행하면 다음 입력도 늦어집니다. [도서 검색 실습](#book/p07-4)에서는 요청이 끝난 순서와 화면을 바꿀 자격을 가진 요청 번호를 따로 확인해 보세요.

[Handler와 메시지 큐](https://developer.android.com/reference/android/os/Handler) · [P07 검색 결과로 돌아가기](#book/p07-4)
