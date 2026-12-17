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
