<!-- Author: JunyoungJung · Created: 2026-12-17 -->

# P04 할 일 · 실행과 촬영 기록

[실습 시작](http://127.0.0.1:8786/#book/p04-1) · [촬영 계획](../../production/p04.toml) · [검수 파일](../../production/p04-release.json) · [시작 코드](../../book/practice/p04/starter/) · [완성 코드](../../book/practice/p04/solution/)

## ‘물 주기’ 두 행 중 한 행만 바뀌는가

창가와 책상 위 화분의 제목을 모두 ‘물 주기’로 정했다. #1은 창가, #2는 책상 위 화분이다. Android 두 Activity는 같은 Room 파일을 읽는다. 한 화면에서 저장한 행을 다른 화면에서 확인하고, #1의 완료를 풀어 같은 초기 조건을 맞췄다. SwiftUI는 독립된 앱에서 같은 제목 두 건을 추가했다.

| 관찰 | Kotlin Compose | Kotlin XML | SwiftUI |
|---|---|---|---|
| 첫 요청 거절 | 미완료 2개 | 미완료 2개 | 미완료 2개 |
| 같은 행 재요청 | #1 완료, 남은 일 1개 | #1 완료, 남은 일 1개 | #1 완료, 남은 일 1개 |
| 미완료 필터 | #2 | #2 | #2 |
| 상세를 열고 복귀 | #2만 보임 | #2만 보임 | #2만 보임 |
| 앱을 종료한 뒤 새 실행 | #1만 완료 | #1만 완료 | #1만 완료 |

[Compose](../../book/practice/p04/solution/app/src/main/java/org/androidatlas/tasks/MainActivity.kt)에서 체크 값은 목록에서 받는다. [XML](../../book/practice/p04/solution/app/src/main/java/org/androidatlas/tasks/XmlActivity.kt)에서는 클릭 리스너에서 CheckBox를 직전 값으로 되돌렸다. 거절 시 데이터가 같아 새 바인딩이 없을 수도 있기 때문이다. [SwiftUI](../../book/practice/p04/solution/iOS/SwiftUI/TaskPairApp.swift)에서는 버튼이 ID를 전달하고 부모가 거절하면 기존 데이터를 유지한다.

## 단계별로 구분한 근거

1. **빈 목록과 ID** · 시작본은 입력란과 빈 목록을 보여 줬다. 1단계에서 같은 제목으로 두 번 추가한 뒤 UI 계층에서 #1과 #2를 확인했다.
2. **필터** · 2단계에서 첫 행을 완료한 뒤 전체는 두 줄, 미완료는 한 줄이었다. 두 화면에서 남은 일은 1개였다.
3. **회전** · 3단계에서 #2 상세를 열고 목록으로 돌아왔다. 책 읽기를 입력하고 추가하지 않은 채 가로와 세로로 돌렸다. 프로세스 번호는 같았고 Logcat에서 최초 onCreate 이후 restored=true 두 건을 확인했다. 두 행과 초안이 유지됐다. 새 프로세스를 시작하자 메모리 목록은 비었다. 시스템이 백그라운드 프로세스를 정리한 뒤 SavedStateHandle로 복원하는 상황은 시험하지 않았다.
4. **파일 저장** · 4단계에서 #1을 완료하고 강제 종료한 뒤 새 프로세스에서 두 행을 확인했다. 디버그 앱의 데이터베이스와 WAL을 복사해 SQLite로 조회했다. [두 행의 실제 조회 결과](../../book/assets/p04-rows.jpg)는 1번의 done이 1, 2번의 done이 0이었다. 사진은 조회 결과를 HTML 표로 표시하고 브라우저에서 촬영했다.
5. **비교와 일괄 삭제** · 위 표는 에뮬레이터의 UI 계층·녹화와 iPhone 시뮬레이터의 [UI 테스트](../../book/practice/p04/solution/iOS/Tests/PairTests.swift)에서 확인한 내용이다. 별도 Android 사본의 DAO에 `DELETE FROM tasks WHERE done = 1`을 연결했다. 버튼을 누른 뒤 화면과 DB에 2번 물 주기 한 행만 남았다. 배포본에서는 직접 풀어 볼 과제로 남겼다.

## 실행 환경과 검증 범위

- Android는 TaskPair의 debug 앱 `org.androidatlas.tasks`다. JBR 21.0.10, Gradle 9.5.0, AGP 9.3.3, Kotlin Compose 플러그인 2.2.10, KSP 2.3.6, Room 2.8.4를 사용했다. compile SDK 36.1, target SDK 36, min SDK 24다. AtlasPhone은 Android 36.1 시스템 이미지, arm64-v8a, 1080 × 2400이다.
- [BoardTest](../../book/practice/p04/solution/app/src/test/java/org/androidatlas/tasks/BoardTest.kt) 네 건은 목록 계산과 선택을 검사한다. DAO를 호출하는 과정은 에뮬레이터에서 따로 관찰했다. 예제에서는 쓰기 실패 때 초안 복구나 오류 표시까지 구현하지 않았다.
- iOS 27.2의 iPhone 17 시뮬레이터에서 TaskPair 스킴의 UI 테스트 한 건이 통과했다. 비교를 위해 소량의 항목을 JSON으로 인코딩해 AppStorage에 보관한다. Android의 SQL, 스키마, 동시 쓰기 동작까지 비교하는 실험은 아니다.
- 빌드와 실행은 Gradle, adb, xcodebuild로 진행했다. Android Studio와 Xcode의 조작법은 글로 제공했다. 실기기와 독립 학습자 검수는 진행하지 않았다.
- 사진 아홉 장과 한국어 자막 영상 다섯 개를 실었다. [재실행 영상](../../media/p04-persist.mp4) 끝에는 재조회가 끝난 화면을 이어 붙였다. [비교 영상](../../media/p04-compare.mp4)의 앞부분은 Compose와 XML의 실제 녹화이며 뒷부분은 SwiftUI 테스트의 거절, 승인, 필터 적용 화면 세 장이다. 영상은 앱의 입력과 목록 영역을 중심으로 잘랐다. 원본과 단계별 파일 해시는 외장 작업 폴더의 `evidence/p04/compose` 아래에 남겼다.

## 교재로 다시 따라가기

브라우저에서 두 ZIP을 내려받아 로컬 배포본과 대조했다. 웹 원고에서 추출한 1~3단계의 코드가 촬영 판본과 일치했고 4단계의 세 교체 지시로 같은 모델을 재구성했다. 5단계의 XML 파일과 Activity, 테스트, iOS 비교판을 더한 뒤 완성본과 비교했다.

재구성한 Android 앱을 다시 빌드해 테스트 네 건을 통과했다. 완성본, 재구성한 APK와 각 설치본의 SHA-256은 `d28d9e7bfd8d879587dd9b625535aaee182ea3dc4f8c6398913fcaacbcd72eda`로 같았다. 기존 데이터를 유지한 채 재설치한 후 미완료 필터, #2 상세, 복귀, XML 실행, DB 두 행을 확인했다.

교재 검사 여섯 건이 통과했다. 390px와 1280px 폭에서 이미지 아홉 장의 디코딩, 페이지 너비, 각 영상의 재생·한글 자막·접을 때 일시정지를 확인했다. 검색 결과와 뒤로 가기, 기초 지식 모달과 응용 링크를 점검했다. 전체 코드 블록 75개의 원문과 색상, 실습 코드의 복사 버튼이 전달한 문자열을 검사했다.
