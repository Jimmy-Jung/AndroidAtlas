---
# Author: JunyoungJung · Created: 2026-12-17
id: v09-3
title: 두 값이 합쳐져 한 화면이 되는 과정
summary: Room의 Flow와 화면의 StateFlow를 구독하는 시점을 살펴봅니다.
applications: [p04-4]
---

‘미완료’를 누르면 화면이 바뀝니다. 이때 DB가 바뀐 걸까요? 같은 화면에 반영되는 입력이 둘입니다. 하나는 DAO가 보내는 전체 목록이고 다른 하나는 사용자가 고른 필터입니다.

## 목록과 필터를 조합하기

`combine(rows, panel)`은 두 쪽에서 처음 값이 나온 뒤 최근 값끼리 짝을 짓습니다. 먼저 두 행이 도착하고 #1이 완료됐다고 해 봅시다. 그다음 필터를 켜면 새 DB 쓰기가 없어도 최근 두 행에 새 필터를 적용할 수 있습니다. 반대로 다른 화면이 #2를 완료하면 필터는 유지한 채 결과가 빈 목록으로 바뀝니다.

`stateIn`은 이렇게 만든 값을 공유하고 현재 값을 읽을 수 있는 `StateFlow`로 제공합니다. 초기값이 빈 목록이라 첫 조회가 끝나기 전에 잠깐 비어 보일 수 있습니다. 빈 목록 안내가 계속 남는 경우와 로딩 중의 한 프레임은 구별해야 합니다.

## 구독자는 언제 쉬나요?

Compose의 `collectAsStateWithLifecycle`과 XML의 `repeatOnLifecycle(STARTED)`는 화면의 수명에 맞춰 수집합니다. 이 예제의 `WhileSubscribed(5000)`은 마지막 구독자가 사라지면 5초 뒤 상위 수집을 멈춥니다. 돌아왔을 때는 마지막 상태가 먼저 보이고 새 조회가 이어질 수 있습니다.

`SharedFlow`를 쓸 때는 재전달할 값의 수를 별도로 고를 수 있습니다. ‘지금 몇 개 남았지?’에는 현재 값이 있는 상태가 잘 맞습니다. ‘방금 한 번 울린 알림을 복귀할 때 또 들려줄까?’는 별도의 질문입니다.

[공식 문서에서 더 읽기](https://developer.android.com/kotlin/flow/stateflow-and-sharedflow) · [P04 4단계로 돌아가기](#book/p04-4)
