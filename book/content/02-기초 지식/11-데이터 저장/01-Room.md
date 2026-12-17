---
# Author: JunyoungJung · Created: 2026-12-17
id: v11-4
title: 체크 한 번으로 바뀐 DB 행 찾기
summary: 엔티티와 DAO의 역할을 구별하고 관찰 쿼리와 트랜잭션을 읽습니다.
applications: [p04-4]
---

두 줄의 제목이 같은 표에서 한 줄만 바꿔 봅시다. SwiftData의 모델을 읽듯이 `Task`를 보면 속성 세 개가 보입니다. Room의 `@Entity(tableName = "tasks")`가 표 이름을 정하고 `@PrimaryKey`가 한 행을 식별합니다.

## 어떤 행을 쓸지 정하는 곳

DAO는 읽기와 쓰기 방법을 선언한 인터페이스입니다. `@Insert`로 두 번 추가하면 자동 생성된 키가 서로 다릅니다. `UPDATE tasks SET done = NOT done WHERE id = :id`에서 마지막 조건은 바꿀 행을 좁힙니다. `:id`에는 함수에 건넨 Long 값이 바인딩됩니다.

한 번의 UPDATE는 SQLite에서 하나의 문장으로 처리됩니다. 여러 쓰기가 모두 성공하거나 함께 취소되어야 한다면 묶을 범위를 정하고 Room의 트랜잭션을 검토합니다. 두 번의 별개 버튼 탭을 같은 트랜잭션으로 묶을 필요는 없습니다.

## 어디서 다시 읽을까요?

`observe`는 `Flow<List<Task>>`를 반환합니다. 관찰하는 표가 바뀌면 쿼리를 다시 실행할 수 있습니다. 행 하나가 바뀌었다는 알림과 결과 목록에서 한 칸만 그린다는 보장은 다릅니다. 이 실습의 쿼리는 전체 목록을 돌려주고 어떤 행을 표시할지는 화면 상태가 결정합니다.

미완료 화면에서 완료 항목이 사라졌다면 전체로 돌아가 보세요. 완료 행이 다시 나타나면 필터가 바뀐 것입니다. 다시 열어도 보이지 않을 때는 DB에 행 자체가 있는지 확인하면 원인을 좁힐 수 있습니다.

[공식 문서에서 더 읽기](https://developer.android.com/training/data-storage/room/async-queries) · [P04 4단계로 돌아가기](#book/p04-4)
