<!-- Author: JunyoungJung · Created: 2026-12-17 -->

# P13 학습 앱 · 실행과 촬영 기록

[시작 코드](../../book/practice/p13/starter/) · [완성 코드](../../book/practice/p13/solution/) · [촬영 계획](../../production/p13.toml) · [검수 파일](../../production/p13-release.json)

## P13.1 목록과 상세

가상 서버는 A ‘목록의 키’와 B ‘화면의 수명’을 돌려준다. 스위치를 끄면 파일만 읽는다. 외부 네트워크 상태나 실제 서버의 가용성은 시험하지 않았다.

| 조건 | 에뮬레이터에서 확인한 내용 |
|---|---|
| 시작본 실행 | 가상 서버 미리보기에 A와 B가 표시됐다. |
| 앱 데이터가 없는 완성본 | [오프라인 첫 실행](../../book/assets/p13-empty.jpg)에서 저장된 강의가 없다는 문구가 보였다. |
| 온라인으로 전환하고 새로고침 | 동기화 완료와 두 행이 나타났다. A, B를 누를 때마다 선택 표시와 상세의 ID가 같은 행으로 바뀌었다. |
| B를 연 채 온라인, 오프라인 순서로 새로고침 | 두 행과 B 선택이 유지됐다. 앱 내부의 lectures.json에서 두 강의와 selectedId B를 확인했다. |
| 강제 종료 후 재실행 | 새 프로세스에서 [저장 목록과 B 상세](../../book/assets/p13-saved.jpg)가 오프라인으로 열렸다. 파일의 두 행과 선택값이 종료 전과 같았다. |

[21초 영상](../../media/p13-offline.mp4)과 [한국어 자막](../../media/p13-offline.vtt)에서 0초는 빈 목록, 3초는 동기화, 7초는 B 선택, 12초는 저장 목록, 16초부터는 재실행 장면이다. ADB로 녹화한 연속 영상에서 앱 내용 영역을 잘라 720 × 960, 24 fps로 변환했다. 사진은 같은 실행에서 얻은 화면을 1080 × 1200으로 잘랐다. 외장 작업 폴더의 `evidence/p13/compose/p13-1/run.json`에 원본과 공개본, APK의 해시와 관찰 기록을 남겼다.

### 검증한 판본과 한계

- 소스 기준은 `424f653`이다. StudyRoom의 `org.androidatlas.learning` debug 앱을 사용했다. Gradle 9.5.0, AGP 9.3.3, Kotlin Compose 플러그인 2.2.10, JBR 21.0.10, compile SDK 36.1, target SDK 36, min SDK 24다. 촬영 기기는 AtlasPhone API 36.1, arm64-v8a, 1080 × 2400 에뮬레이터다.
- 시작본과 완성본에서 Gradle로 debug APK를 빌드했다. 시작본 사본에 본문이 인용한 파일 네 개를 적용한 결과도 완성본의 입력 파일 39개와 일치했다. 이 사본을 별도로 빌드하고 같은 로컬 단위 검사를 실행했다.
- [CatalogTest](../../book/practice/p13/solution/app/src/test/java/org/androidatlas/learning/CatalogTest.kt) 세 건이 통과했다. 첫 오프라인 조회, 동기화 뒤 오프라인 복원, 새 목록의 순서를 뒤집은 뒤에도 같은 ID를 여는 동작을 메모리 저장소로 검사했다. 파일 저장과 프로세스 종료는 에뮬레이터에서 별도로 확인했다.
- 빌드와 설치, 조작은 Gradle과 adb로 수행했다. Android Studio의 메뉴 조작, 실기기, 저장 장치 오류, 여러 프로세스의 동시 쓰기는 검사하지 않았다.
