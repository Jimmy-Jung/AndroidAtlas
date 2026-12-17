---
# Author: JunyoungJung · Created: 2026-12-17
id: p04-4
title: Room에 두 행을 저장하고 다시 열기
summary: Room에 쓰는 요청과 Flow로 목록을 받는 경로를 분리하고 재실행 결과를 DB에서 대조합니다.
prerequisites: ["v09-2","v09-3","v11-4"]
---

회전해도 남았던 두 줄이 앱을 종료하면 사라졌습니다. 이제 ‘추가’를 누른 행을 디스크에 씁니다. 초안을 입력할 때마다 새 행을 만들면 어떻게 될까요? 아직 추가하지 않은 ‘책 읽기’까지 남게 됩니다. 저장하는 시점은 지금도 **추가 버튼을 누른 순간**입니다.

## DAO에서 읽기와 쓰기를 구별하기

시작본의 `app/build.gradle.kts`에 Room 2.8.4와 KSP 설정이 들어 있습니다. `Task.kt`의 `@Entity`가 가리키는 표는 `tasks`입니다. 비어 있는 **TaskDao.kt 전체**를 교체하세요.

:::code
file: practice/p04/solution/app/src/main/java/org/androidatlas/tasks/TaskDao.kt
:::

`observe()`는 구독할 수 있는 조회 결과를 돌려줍니다. `ORDER BY id` 덕분에 다시 열어도 낮은 번호가 먼저 보입니다. `insert`와 `toggle`은 호출 한 번에 쓰기 한 번을 수행합니다. `WHERE id = :id`가 빠지면 같은 제목이든 다른 제목이든 모든 행이 뒤집힙니다.

`TaskDb.get`은 이 앱 프로세스에서 같은 DB 객체를 다시 쓰게 합니다. 프로세스가 사라지면 그 객체도 사라지지만, 다음에 `pair.db`를 열어 행을 읽을 수 있습니다. SwiftData를 썼다면 모델, 저장할 파일, 조회 결과를 읽는 화면을 각각 찾아보세요.

## 메모리 목록을 조회 결과로 바꾸기

**TaskModel.kt**의 `private val rows = MutableStateFlow(...)` 한 줄을 다음 두 줄로 바꿉니다. 바로 위의 `panel`은 남겨 두세요.

:::code
file: practice/p04/solution/app/src/main/java/org/androidatlas/tasks/TaskModel.kt
start: 'private val dao'
end: 'private val rows = dao.observe()'
:::

같은 파일에서 **fun add()부터 파일 끝까지** 아래 코드로 교체합니다. 맨 마지막 중괄호가 클래스까지 닫습니다.

:::code
file: practice/p04/solution/app/src/main/java/org/androidatlas/tasks/TaskModel.kt
start: 'fun add()'
:::

이제 새 항목은 기본 ID인 0을 사용하고 Room이 저장할 때 번호를 부여합니다. 완료를 누르면 `toggle`이 해당 행을 바꿉니다. 관찰 중인 표가 바뀌면 Room이 쿼리를 다시 실행하고, 그 결과로 `Board`가 다시 만들어집니다. 같은 탭에서 메모리 목록까지 따로 뒤집을 필요가 없습니다.

이 샘플은 쓰기 요청을 시작한 직후 초안을 비웁니다. 입력란이 비었다는 사실만으로 저장 성공을 판단하지 마세요. 쓰기 실패 시 초안을 되돌리거나 오류를 표시하는 처리는 여기서 다루지 않습니다.

## 앱을 다시 열고 같은 행 찾기

처음 Room을 연결하면 목록이 비어 있습니다. ‘물 주기’를 두 번 추가하고 #1만 체크하세요. 화면에 **남은 일 1개**가 나타날 때까지 기다립니다. 미완료를 눌러 #2가 맞는지 보고 전체로 돌아옵니다. Stop을 누른 다음 다시 Run을 누르세요. 이미 실습한 기기라면 다시 추가하기 전에 기존 행의 번호부터 확인합니다.

![재실행 후 같은 제목 두 건 중 1번만 체크된 화면](../../../assets/p04-reopen.jpg)

## 화면에서 한 번, 데이터베이스에서 한 번

앱이 실행 중인 상태에서 Android Studio의 **View → Tool Windows → App Inspection**을 엽니다. 가상 기기의 `org.androidatlas.tasks` 프로세스를 고르고 **Database Inspector**에서 `pair.db` 아래 `tasks`를 여세요. API 26 이상인 기기를 사용합니다. 아직 표가 안 보이면 앱에서 목록을 먼저 열고 연결한 프로세스를 다시 확인하세요.

조회 창에서 `SELECT id, title, done FROM tasks ORDER BY id;`를 실행하세요. 아래 표는 에뮬레이터의 DB 파일을 복사해 같은 SQL을 실행한 결과를 브라우저에 표시한 화면입니다.

![실제 조회 결과에서 같은 제목의 1번은 done 1이고 2번은 done 0이다](../../../assets/p04-rows.jpg)

미완료를 누르고 다시 조회해 보세요. 화면은 한 줄이어도 DB에 두 줄이 있어야 합니다. 두 줄 모두 1이라면 UPDATE의 조건을, DB는 맞는데 화면만 다르다면 `visible`과 `left`가 어느 목록에서 나오는지 확인합니다.

[코루틴과 쓰기](#book/v09-2) · [Flow 수집](#book/v09-3) · [Room에서 행 읽기](#book/v11-4) · [Database Inspector 사용법](https://developer.android.com/studio/inspect/database)
