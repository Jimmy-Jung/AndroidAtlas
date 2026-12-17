<!-- Author: JunyoungJung · Created: 2026-12-17 -->

# P06 가계부 · 지출과 월 합계 실행 기록

[실습 시작](http://127.0.0.1:8786/#book/p06-1) · [촬영 계획](../../production/p06.toml) · [검수 파일](../../production/p06-release.json) · [시작 코드](../../book/practice/p06/starter/) · [완성 코드](../../book/practice/p06/solution/)

## 원 단위와 월 경계

12월 30일과 31일의 지출이 새해 첫날의 지출과 섞이는지 검사했다. [금액 입력 영상](../../media/p06-entry.mp4)은 시작본에 1단계 변경을 적용한 앱에서, [월 전환 영상](../../media/p06-month.mp4)은 같은 앱 ID로 2단계를 덮어 설치한 뒤 찍었다. 날짜는 예시 영수증 세 장에 맞춰 고정했다.

| 조작 | 실행 화면 | 저장 내역 |
|---|---|---|
| 1단계에서 빈칸과 0원을 차례로 저장 시도 | 안내와 전체 0건 | 이후 첫 정상 거래 번호가 1이었다. |
| 12월 30일에 1000, 31일에 2000 입력 | 전체 2건 | #1과 #2, 두 행만 조회됐다. |
| 2단계로 다시 실행 | 2026-12 · 2건, 월 합계 3,000원 | 각 번호의 날짜와 원 단위 금액이 같았다. |
| 1월 1일 선택 후 700 입력 | 2027-01 · 0건에서 1건, 월 합계 700원 | #3이 2027-01-01에 추가됐다. |
| 12월 31일 선택 | 2026-12 · 2건, 월 합계 3,000원 | #1과 #2만 보였다. |
| 강제 종료 후 새 프로세스에서 두 달 다시 열기 | 12월 3,000원, 1월 700원 | DB에서 아래 세 행을 읽었다. |

앱의 디버그 데이터베이스 `ledger.db`와 부속 파일을 기기에서 복사해 SQLite로 열었다. `SELECT id, day, won FROM expenses ORDER BY id`의 결과다.

| id | day | won |
|---|---|---|
| 1 | 2026-12-30 | 1000 |
| 2 | 2026-12-31 | 2000 |
| 3 | 2027-01-01 | 700 |

같은 복사본에서 [V11.3](../../book/content/02-기초%20지식/11-데이터%20저장/02-SQLite.md)의 월별 집계 쿼리는 2와 3000을 돌려줬다. 상세 쿼리의 실행 계획은 `SEARCH expenses USING INDEX index_expenses_day`였다. 이 결과로 대량 데이터에서의 성능은 판단하지 않았다.

## 판본과 검증 범위

- WonLedger의 debug 앱 ID는 `org.androidatlas.ledger`다. JBR 21.0.10, Gradle 9.5.0, AGP 9.3.3, Kotlin Compose 플러그인 2.2.10, KSP 2.3.6, Room 2.8.4를 썼다. compile SDK 36.1, target SDK 36, min SDK 26이다. 기기는 AtlasPhone 에뮬레이터 API 36.1, arm64-v8a, 1080 × 2400이다.
- 시작본의 미리보기 화면에서 빈 목록을 확인했다. 가짜 저장소 테스트 1건, 1단계에서 금액과 저장 검사를 더한 3건, 2단계에서 날짜 경계와 합계 검사를 더한 5건이 각각 통과했다. 가짜 저장소의 두 번째 쓰기가 실패하면 첫 번째 쓰기는 남는다. 이 테스트는 트랜잭션의 원자성을 증명하지 않는다.
- 출판 함수가 생성한 시작 ZIP을 풀고 렌더링된 본문의 Kotlin 코드와 버튼 문구 변경을 적용했다. 촬영 뒤 버전 목록 파일 끝의 빈 줄을 정리했고 세 판본 모두 APK가 바뀌지 않았다. 1단계 입력 파일 41개는 정리한 사본과 일치했고, 2단계 파일 43개는 해당 시점의 완성 ZIP과 일치했다. 재구성한 앱도 빌드와 단위 테스트 5건을 통과했다. 2단계와 재구성 APK의 전체 SHA-256은 달랐고 ZIP 안의 모든 파일명과 압축을 푼 각 파일의 SHA-256은 일치했다.
- 사진 다섯 장과 영상 두 편은 adb로 촬영했다. 공개본에서는 앱 영역을 잘라 냈고 두 영상 끝에 마지막 프레임을 2초 더 표시했다. 영상은 입력과 월 전환을 보여 준다. 강제 종료 뒤 재조회는 기기 UI 계층과 DB로 별도 확인했다. 원본, 관찰 결과, 해시는 외장 작업 폴더 `evidence/p06/compose`에 남겼다.
- [Kotlin 정수 변환](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.text/to-long-or-null.html), [Room 비동기 쿼리](https://developer.android.com/training/data-storage/room/async-queries), [Database Inspector 메뉴](https://developer.android.com/studio/inspect/database)를 공식 문서와 대조했다. 빌드와 기기 조작은 Gradle과 adb로 했다. IDE 직접 조작, 실기기, 별도 iOS 구현은 검사하지 않았다.
