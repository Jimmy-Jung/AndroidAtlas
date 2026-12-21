---
# 작성자: 정준영 · 작성일: 2026-12-21
id: v19-4
title: 재구성이 더 잦은데 스크롤이 부드러운 이유
summary: 같은 스크롤을 두 번 기록하고 프레임의 예상 종료 시각을 넘긴 작업을 찾습니다.
applications: [p11-5]
related: [v12-3, v12-4, v19-5]
---

스크롤 한 번에 재구성 기록이 25개인 앱과 59개인 앱이 있습니다. 어느 쪽에서 더 오래 기다렸을까요? SwiftUI의 `body`가 몇 번 실행됐는지만 보고 화면이 끊긴 원인을 고르기 어려운 것처럼, Compose에서도 시간과 순서를 함께 봐야 합니다.

## 기록을 펼치기 전에

[FrameLab](https://github.com/Jimmy-Jung/AndroidAtlas/tree/main/labs/graphics)에서 `slow=true`와 `false`로 같은 목록을 850 ms 동안 밀어 보세요. 같은 APK를 다시 시작해 첫 항목과 스크롤 거리를 맞춥니다. `slow`는 첫 줄의 오프셋을 표시한 뒤 아래 블록에서 기다릴지 정합니다.

```kotlin
SideEffect {
    Trace.beginSection("MeterCommit")
    try {
        if (slow) Thread.sleep(38) // 지연 재현 전용
    } finally {
        Trace.endSection()
    }
}
```

`SideEffect`는 구성이 성공적으로 반영된 뒤에 실행됩니다. 메인 스레드가 여기서 쉬면 CPU를 계속 쓰지 않아도 다음 작업이 밀립니다. 각 기록에서 **앱 프레임이 시작한 때부터 예상 종료 시각까지**를 먼저 표시하고, 기다리는 구간이 그 안에 다 들어가는지 확인하세요.

![프레임 33696과 35576의 측정 시작과 재구성 시간 비교](../../../assets/frame-timeline.svg)

두 프레임 모두 `doFrame` 안의 `Compose:recompose`는 한 번입니다. 그림에서 점선을 넘긴 긴 막대는 재구성 다음에 실행한 `MeterCommit`입니다. 35576번에서는 38.433 ms가 지나서야 이 구간을 벗어났습니다. 크기 측정은 45.011 ms에 시작했고 앱 프레임은 51.614 ms에 끝났습니다. 33696번의 앱 프레임 전체는 10.055 ms였습니다.

## 한 장면을 전체 기록과 대조하기

같은 API 36 에뮬레이터에서 순서를 바꿔 두 차례 기록했습니다. 표는 각 4.5초 동안 잡힌 앱의 `Compose:recompose` 구간 수와 FrameTimeline의 앱 마감 초과 수입니다. 한 컴포넌트의 실행 횟수와 앱 전체의 재구성 구간은 단위가 다릅니다.

| 조건 | 재구성 구간 | 앱 마감 초과 / 앱 프레임 |
|---|---:|---:|
| 1차, 대기 있음 | 12 | 5 / 5 |
| 1차, 대기 없음 | 53 | 13 / 43 |
| 2차, 대기 없음 | 59 | 13 / 50 |
| 2차, 대기 있음 | 25 | 17 / 17 |

대기를 뺀 뒤에도 늦은 프레임이 남습니다. 앱이 마감을 지켜도 화면 합성이 늦을 수 있습니다. Perfetto의 `App Deadline Missed`와 표시 결과인 `Late Present`를 따로 읽어 보세요. 기록이 비었다면 `scroll.pbtxt`의 앱 이름과 `MeterCommit` 검색 결과부터 확인합니다.

P11의 영상이 멈추면 먼저 일시정지 버튼을 눌러 보세요. 버튼이 제때 바뀐다면 플레이어가 다음 데이터를 기다리는지도 살펴봅니다. 위 실험에서 넣은 지연은 앱의 UI 작업을 구별하기 위한 것이며 네트워크 속도를 측정하지 않습니다.

[FrameTimeline 판정](https://perfetto.dev/docs/data-sources/frametimeline) · [Compose의 SideEffect](https://developer.android.com/develop/ui/compose/side-effects) · [P11 5단계로 돌아가기](#book/p11-5)
