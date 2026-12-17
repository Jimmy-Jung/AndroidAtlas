---
# Author: JunyoungJung · Created: 2026-12-17
id: v11-4
title: 체크 한 번으로 바뀐 DB 행 찾기
summary: 엔티티와 DAO의 역할을 구별하고 관찰 쿼리와 트랜잭션을 읽습니다.
applications: [p04-4, p05-3, p06-4, p13-3]
---

두 줄의 제목이 같은 표에서 한 줄만 바꿔 봅시다. SwiftData의 모델을 읽듯이 `Task`를 보면 속성 세 개가 보입니다. Room의 `@Entity(tableName = "tasks")`가 표 이름을 정하고 `@PrimaryKey`가 한 행을 식별합니다.

## 어떤 행을 쓸지 정하는 곳

DAO는 읽기와 쓰기 방법을 선언한 인터페이스입니다. `@Insert`로 두 번 추가하면 자동 생성된 키가 서로 다릅니다. `UPDATE tasks SET done = NOT done WHERE id = :id`에서 마지막 조건은 바꿀 행을 좁힙니다. `:id`에는 함수에 건넨 Long 값이 바인딩됩니다.

한 번의 UPDATE는 SQLite에서 하나의 문장으로 처리됩니다. 여러 쓰기가 모두 성공하거나 함께 취소되어야 한다면 묶을 범위를 정하고 Room의 트랜잭션을 검토합니다. 두 번의 별개 버튼 탭을 같은 트랜잭션으로 묶을 필요는 없습니다.

## 어디서 다시 읽을까요?

`observe`는 `Flow<List<Task>>`를 반환합니다. 관찰하는 표가 바뀌면 쿼리를 다시 실행할 수 있습니다. 행 하나가 바뀌었다는 알림과 결과 목록에서 한 칸만 그린다는 보장은 다릅니다. 이 실습의 쿼리는 전체 목록을 돌려주고 어떤 행을 표시할지는 화면 상태가 결정합니다.

미완료 화면에서 완료 항목이 사라졌다면 전체로 돌아가 보세요. 완료 행이 다시 나타나면 필터가 바뀐 것입니다. 다시 열어도 보이지 않을 때는 DB에 행 자체가 있는지 확인하면 원인을 좁힐 수 있습니다.

[공식 문서에서 더 읽기](https://developer.android.com/training/data-storage/room/async-queries) · [P04 4단계로 돌아가기](#book/p04-4)

## 같은 30초를 가리키는 두 행

시간만으로 강의 필기를 찾으면 A의 30초와 B의 30초가 겹칩니다. 강의 ID만으로 찾으면 A의 30초와 50초가 겹치지요. 두 값을 묶어 한 행을 식별하는 방법을 **복합 기본 키**라고 합니다.

`@Entity(primaryKeys = ["lectureId", "positionMs"])`로 선언한 표에 A의 30000, B의 30000을 차례로 저장해 보세요. 다음에 A의 30000을 `@Upsert`로 저장하면 두 키 값이 모두 같은 첫 행을 갱신합니다. 행 수는 여전히 두 개입니다. 이 방법을 쓰면 같은 강의의 같은 밀리초에는 필기 한 건만 둘 수 있습니다.

그런데 B 화면에 A의 메모가 보입니다. 기본 키가 틀렸을까요? 먼저 표에서 두 행의 값을 읽어 봅시다. 두 메모가 서로 다르다면 전체 결과에서 B의 행만 골랐는지 확인하세요. 한 행을 갱신하는 규칙과 화면에 표시할 여러 행을 고르는 규칙은 각각 정해야 합니다.

[Room의 복합 키](https://developer.android.com/training/data-storage/room/defining-data) · [Upsert](https://developer.android.com/reference/androidx/room/Upsert) · [P13 3단계에서 두 강의의 필기 비교하기](#book/p13-3) · [P05 3단계로 돌아가기](#book/p05-3)

## 출금과 입금을 따로 저장하면

생활비에서 500원을 빼는 행을 추가했습니다. 바로 다음에 저축에 500원을 더하는 행을 넣다가 오류가 났습니다. 출금 한 건만 보면 완전한 행입니다. 그런데 두 계정의 잔액을 더하면 500원이 사라집니다. 이체 한 건의 성공 여부를 판단하려면 두 행을 묶어야 합니다.

:::code
file: practice/p06/solution/app/src/main/java/org/androidatlas/ledger/TransferDb.kt
start: '    @Transaction'
end: '    }'
:::

Room은 이 메서드를 트랜잭션 안에서 실행합니다. 정상 반환하면 변경을 확정하고, 두 번째 쓰기의 예외가 메서드 밖으로 나가면 먼저 수행한 쓰기도 취소합니다. 실패 직전 상태로 되돌리는 이 동작을 **롤백**이라고 합니다. 첫 번째 출금 전에 이미 끝난 다른 이체는 취소하지 않습니다.

그렇다면 첫 줄에 붙인 @Transaction만 확인하면 될까요? 두 번째 쓰기가 충돌을 무시하도록 구성돼 있다면 삽입을 건너뛰어도 예외 없이 반환할 수 있습니다. 실패를 어떤 방식으로 전달하는지와 그 실패가 어디까지 전해지는지도 함께 봐야 합니다. 실습은 기본 충돌 처리 방식을 유지하고, 화면 쪽에서 예외를 받아 안내합니다.

[Room 트랜잭션](https://developer.android.com/reference/androidx/room/Transaction) · [삽입 시 충돌 처리](https://developer.android.com/reference/androidx/room/Insert) · [P06 4단계에서 이체의 앞뒤 비교하기](#book/p06-4)
