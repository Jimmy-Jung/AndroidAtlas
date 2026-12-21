---
# Author: 정준영 · Created: 2026-12-21
id: v05-4
title: 함수 호출이 앱 밖으로 나가는 순간
summary: 프로세스 목록을 가져오는 동안 Binder 요청이 어디로 가고 어느 스레드에 답이 돌아오는지 확인합니다.
applications: [p10-3]
---

[시스템 카드에서 음악을 멈출 때](#book/p10-3) 손가락이 닿는 곳과 재생을 맡은 곳은 떨어져 있습니다. iOS의 제어 센터에서 재생을 다뤄 봤다면 익숙한 장면입니다. Android에서 이런 경계를 건너는 호출은 어떻게 찾아낼까요? 재생 전체를 추적하기 전에, 결과 한 번을 돌려받는 짧은 요청으로 관찰할 범위를 좁혀 보겠습니다.

## 먼저 확인할 두 줄

[RuntimeLab](https://github.com/Jimmy-Jung/AndroidAtlas/tree/main/labs/runtime)의 디버그 앱에서 ‘12 + 입력’을 누르면 `InputFragment.acceptInput`이 메인 큐에 작업을 보냅니다. 프로세스 목록을 요청한 뒤 메인 스레드가 곧바로 다음 일을 할 수 있을까요? Logcat에서 `tag:RuntimeLab`으로 거르고 같은 번호의 `call`과 `return`을 찾으세요.

```kotlin
Trace.beginSection("Lab.runningProcesses")
val processes = try {
    manager.runningAppProcesses
} finally {
    Trace.endSection()
}
```

`manager`는 `ActivityManager`입니다. `runningAppProcesses`는 Kotlin에서 속성처럼 보이지만, 이 실행에서는 다른 프로세스에 목록을 요청하고 결과를 기다렸습니다. `return #1`은 호출 결과에서 자기 PID를 찾은 뒤에 찍습니다. `finally`는 실패했을 때도 추적 구간을 닫습니다.

## 실제로 건넌 경계 찾기

검증한 기기의 시스템 추적에서 `Lab.runningProcesses` 안에 있던 Binder 이벤트를 추렸습니다. 숫자는 실행 때마다 달라집니다. 먼저 앱과 `system_server`의 PID를 적어 두고, 요청과 응답의 목적지를 보세요.

| 요청부터 반환까지 | Binder 기록 |
| --- | --- |
| 구간 시작 | `B\|4011\|Lab.runningProcesses` |
| 요청 전송 | 트랜잭션 195085, 목적지 PID 683 |
| 시스템에서 처리 | PID 683의 스레드 1877이 195085 수신 |
| 응답 수신 | 스레드 1877이 보낸 195087을 4011이 수신 |
| 구간 종료 | `E\|4011` |

Binder는 프로세스 사이에 호출과 응답을 전달합니다. 호출 양쪽에서 주고받을 데이터를 순서에 맞춰 쓰고 읽는 그릇이 `Parcel`입니다. 앱이 받은 목록은 시스템 프로세스 안의 객체를 그대로 가리키지 않습니다. 여기서 추적으로 확인한 것은 목적지와 응답 순서까지입니다. 커널 이벤트에서 Parcel 안의 개별 필드 값을 읽은 것은 아닙니다.

## 내 기기에서도 찾아보려면

선택 실험으로 [추적 명령](https://github.com/Jimmy-Jung/AndroidAtlas/blob/main/docs/production/runtime.md)을 따라 보세요. 버튼을 누르기 전에 기록을 시작하고 `return` 뒤에 멈춥니다. `binder_driver`가 제공되지 않는 기기라면 앱의 `call`부터 `return`까지만 표시하고 상대 스레드는 미확인으로 남기세요.

시스템 카드로 돌아가면 ‘멈춤을 요청함’과 ‘실제 재생이 멈춤’을 별도로 확인합니다. 이번 조회가 동기로 끝났다고 해서 재생 요청도 함수가 돌아오는 순간 끝났다고 볼 수 있을까요?

[Binder 호출 구조](https://source.android.com/docs/core/architecture/ipc/binder-overview) · [Parcel](https://developer.android.com/reference/android/os/Parcel) · [P10 시스템 카드로 돌아가기](#book/p10-3)
