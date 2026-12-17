<!-- Author: JunyoungJung · Created: 2026-12-17 -->

# P05 메모장 · 실행과 촬영 기록

[촬영 계획](../../production/p05.toml) · [검수 파일](../../production/p05-release.json) · [시작 코드](../../book/practice/p05/starter/) · [완성 코드](../../book/practice/p05/solution/)

## 1·2단계에서 원본과 초안 비교

`3f2cbad`의 NotePad를 두 번 실행했다. ‘아침 산책’에 ‘강변’ 하나가 달린 초기 상태에서 상세를 열고 편집을 시작했다. ‘겨울 산책’과 ‘눈 추가’를 차례로 누르고 취소했다. 아래는 에뮬레이터의 화면과 UI 트리에서 관찰한 결과다.

| 시점 | 시작 코드 | 2단계 |
|---|---|---|
| 편집 중 원본 | 아침 산책 · 강변, 눈 | 아침 산책 · 강변 |
| 편집 중 초안 | 겨울 산책 · 강변, 눈 | 겨울 산책 · 강변, 눈 |
| 취소 직후 상세 | 아침 산책 · 강변, 눈 | 아침 산책 · 강변 |
| 목록 복귀와 상세 다시 열기 | 아침 산책 · 강변, 눈 | 아침 산책 · 강변 |

[EditorTest.kt](../../book/practice/p05/solution/app/src/test/java/org/androidatlas/notes/EditorTest.kt)를 시작 코드의 외장 사본에 넣었다. 편집 도중과 취소 후의 태그 검사가 각각 실패했다. `Editor.begin`의 `copy`에 새 목록을 넘긴 뒤 같은 두 검사가 통과했다. 목록 객체 자체의 동등성에 의존하지 않도록 다시 연 제목과 태그 원소를 확인했다.

JDK 디버거로 같은 로컬 JVM 검사를 중단했다. 재현하려면 프로젝트에서 `./gradlew :app:testDebugUnitTest --debug-jvm --rerun`을 실행하고 별도 터미널에서 `jdb -attach localhost:5005`로 접속한다. 15행에 첫 단언이 있는 판본에서 아래 명령을 한 줄씩 실행한다. 첫 cont 뒤 중단점에 도달할 때까지 기다린다.

```text
stop at org.androidatlas.notes.EditorTest:15
cont
print original == draft
print original.tags == draft.tags
print original.tags.toString()
print draft.tags.toString()
print original.title
print draft.title
cont
```

[수정 전](../../book/assets/p05-before.jpg)과 [수정 후](../../book/assets/p05-after.jpg)에 메모 객체 비교는 모두 false였다. 목록 참조 비교만 true에서 false로 바뀌었다. Kotlin의 `===`에 해당하는 자바 식이다. Swift 6.4.2로 원고의 비교 예제도 실행했다. 문자열 배열을 쓴 원본에는 강변만 남았고, 클래스 요소 이름을 고치자 원본의 첫 요소에서도 눈이 출력됐다.

## 실행과 공개본 검수 범위

- JBR 21.0.10, Gradle 9.5.0, AGP 9.3.3, Kotlin Compose 플러그인 2.2.10으로 `org.androidatlas.notes`의 debug 앱 두 개를 빌드했다. compile SDK 36.1, target SDK 36, min SDK 24다. AtlasPhone API 36.1, arm64-v8a, 1080 × 2400에서 adb로 설치와 실행을 확인했다.
- 에뮬레이터 사진 3장과 JDB 출력의 브라우저 사진 2장을 사용했다. [실패 영상](../../media/p05-leak.mp4)과 [수정 후 영상](../../media/p05-isolate.mp4)은 각각 20초다. 앱 녹화에서 화면 여백을 자르고 마지막 프레임을 14초 지점까지 유지했다. 다음 6초는 같은 입력을 사용한 단위 검사의 JDB 출력 사진이다. IDE 조작을 녹화하지 않았다.
- 원본과 해시는 외장 작업 폴더의 `evidence/p05/compose`에 보관했다. Atlas 검사와 사이트 생성 후 시작 ZIP에 원고의 검사 파일과 함수 교체를 적용해 2단계 ZIP 36개 파일과 바이트 단위로 대조했다. Chrome에서 사진 다섯 장 로딩, 두 영상의 재생과 일시 정지, 각 자막 트랙의 큐 6개를 확인했다. 390px 너비의 2단계 본문에서 수평 넘침이 없었다.
- 저장 전 메모리 동작을 검증했다. 물리 기기와 독립 학습자 검수는 수행하지 않았다.

## 3·4단계 · 회전, 저장, 이전

2026-12-17에 같은 AtlasPhone에서 같은 패키지와 debug 서명을 사용했다. macOS의 Gradle Wrapper로 빌드했다. 위 환경에 KSP 2.3.6, Room 2.8.4, Lifecycle 2.10.0을 추가했다. 4단계에는 Preferences DataStore 1.1.7도 포함했다. Android Studio의 동기화와 Inspector 화면은 녹화하지 않았다. [시작 자료의 버전 1 SQLite 파일](../../book/practice/p05/starter/app/src/main/assets/walk-v1.db)은 3단계부터 복사해 쓴다. 1·2단계는 이 파일을 열지 않는다.

| 조작 | 관찰 |
|---|---|
| 1번 편집 → 겨울 산책 → 눈 추가 → 가로와 세로 회전 | [세로 복귀](../../book/assets/p05-restored.jpg) 뒤 초안에 겨울 산책과 강변, 눈이 남았다. 저장본은 아침 산책과 강변이었다. |
| 시스템 뒤로 가기 → 다시 편집 후 취소 | 두 번 모두 아침 산책 상세로 돌아왔다. 취소 뒤 실제 1번 행은 아침 산책과 강변이었다. |
| 같은 변경을 저장 → 목록 → 강제 종료와 새 실행 | [상세](../../book/assets/p05-saved.jpg)와 새 목록에 겨울 산책과 두 태그가 남았다. 2번은 가을 소풍과 단풍이었다. |
| 설치된 3단계 앱에 완성 APK를 adb install -r로 설치 | [실제 DB 조회](../../book/assets/p05-rows.jpg)에서 user_version이 1에서 2로 바뀌었다. 두 행의 id, title, tags는 유지되고 saves는 양쪽 모두 0이었다. |
| 제목순 선택 → 강제 종료 → 실행 | [목록](../../book/assets/p05-reopened.jpg)에 현재 제목순, 2번과 1번 순으로 표시됐다. |
| xyz 입력 → 키보드 닫기 → 전체 보기 | [빈 결과](../../book/assets/p05-empty.jpg)에서 두 메모가 다시 2번, 1번 순으로 나타났다. |

취소·저장·이전 시점에 쓰기를 멈춘 뒤 디버그 앱의 DB와 WAL을 각각 복사하고 SQLite에서 `PRAGMA user_version`과 `SELECT * FROM notes ORDER BY id`를 실행했다. 해당 세 조회 결과를 브라우저에 표시했다. 사진의 ‘취소 후’는 두 번째 편집을 취소한 시점이다. 사용자의 임의 태그 입력, 프로세스 사망 후 초안 복원, 물리 기기와 독립 학습자 시험은 범위에 포함하지 않았다.

## 내려받아 다시 만든 메모장

로컬 출판 함수의 HTTP 응답에서 시작과 완성 ZIP을 받아 macOS에서 unzip으로 풀었다. 두 폴더 모두 배포 대상 소스와 대조하고 실행 권한이 있는 gradlew로 assembleDebug와 testDebugUnitTest를 실행했다. 시작본 자체에는 단위 검사가 없다. 2단계의 검사 파일을 넣고 3단계의 여섯 Kotlin 파일과 app 빌드 설정을 적용한 뒤 빌드했다. 이어서 4단계의 파일 다섯 개를 적용한 과제 직전 앱을 빌드했다. 위 목록에서 첫 번째로 보이는 2번을 열어 제목을 그대로 저장했다. DB에서 2번만 saves가 1이 됐다.

검색 함수를 추가하기 전에 SearchTest가 visible을 찾지 못하는 것을 확인했다. 시작 자료에서 이어 만든 프로젝트에 풀이의 검색 함수와 화면 변경을 적용했다. 완성본과 app/src가 같았고 두 프로젝트 모두 단위 검사 5건이 통과했다. 검색 검사는 제목에만 있는 ‘산책’, 태그에만 있는 ‘강변’, 빈 검색어를 순서대로 전달한다. 저장할 메모를 떠 둔 뒤 태그를 더해도 앞서 복사한 내용이 바뀌지 않는지, 한 행의 태그를 두 값으로 다시 읽을 수 있는지도 확인했다.

[3단계 영상](../../media/p05-draft.mp4) 25초와 [4단계 영상](../../media/p05-update.mp4) 31초는 기기 화면을 녹화하고 마지막 정지 화면을 연장했다. 가로로 바뀌는 동안에는 기기 녹화의 검은 여백이 보인다. 한국어 자막은 각 MP4와 같은 이름의 VTT다. Chrome에서 첫 절 시간표의 0:00, 0:20, 0:40, 1:05와 네 실습 주소를 대조했다. 3단계 재생에서 4단계로 넘어갈 때 자막 교체와 4단계 링크 이동을 확인했다. 너비 390px에서 두 절의 사진 다섯 장이 열렸고 본문 너비는 각각 351px였다.

시작 ZIP에서 과제를 완성한 앱과 완성 ZIP의 앱을 차례로 같은 에뮬레이터에 설치했다. 각각 xyz 입력 후 두 제목이 사라지고 ‘검색 결과가 없습니다’가 보였다. 전체 보기를 누르면 2번과 1번 순으로 돌아왔다. 외장 작업 폴더에 두 APK와 원본 녹화, 단계별 해시 및 관찰 기록을 보관했다.
