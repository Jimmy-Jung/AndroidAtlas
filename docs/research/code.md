<!-- Author: JunyoungJung · Created: 2026-12-17 -->

# 실습을 설계할 때 읽은 코드

[설계 근거](../01_reference.md) · [프로젝트 요구사항](../projects.md)

2026-12-17에 GitHub API로 각 저장소의 커밋을 고정하고 아래 파일을 읽었다. 수업에서는 해당 파일의 일부를 추적한다. 완성 앱을 그대로 복제하거나 샘플의 구조를 정답으로 정하지 않는다. 소스를 읽어 확인한 범위이며 앱 실행 결과는 포함하지 않는다.

| 실습 | 코드에서 확인한 동작 | 독자가 확인할 질문 |
|---|---|---|
| P04 할 일 | [Architecture Samples의 TasksViewModel](https://github.com/android/architecture-samples/blob/ee66e1526b84c026615df032c705842b7d2a521f/app/src/main/java/com/example/android/architecture/blueprints/todoapp/tasks/TasksViewModel.kt#L58-L105)은 저장소의 할 일 목록과 선택한 필터를 결합한 뒤 화면 상태를 만든다. | 완료 표시를 바꾼 후 필터까지 바꾸면 원본 목록과 화면 목록 중 어느 쪽이 달라지는가? |
| P08 날씨 · P13 강의 목록 | [Now in Android의 OfflineFirstNewsRepository](https://github.com/android/nowinandroid/blob/2982e63cb691ad49cd009aab43dc206fee6699c2/core/data/src/main/kotlin/com/google/samples/apps/nowinandroid/core/data/repository/OfflineFirstNewsRepository.kt#L48-L128)는 DAO에서 읽은 목록을 Flow로 제공하며 별도 동기화 과정에서 새 항목을 저장한다. | 오프라인일 때 마지막 목록과 갱신 실패를 함께 표시하려면 화면은 무엇을 관찰해야 하는가? |
| P10 음악 | [Media3 데모 진입 클래스](https://github.com/androidx/media/blob/8c6678b657ede1e7883fc164ef73ed483c7796c3/demos/session/src/main/java/androidx/media3/demo/session/PlaybackService.kt#L25-L41)에서 상위 [DemoPlaybackService](https://github.com/androidx/media/blob/8c6678b657ede1e7883fc164ef73ed483c7796c3/demos/session_service/src/main/java/androidx/media3/demo/session/DemoPlaybackService.kt#L134-L165)로 이동하면 서비스 생성과 종료 시 세션 준비 및 자원 해제를 볼 수 있다. | 재생 화면을 닫는 시점과 플레이어를 해제하는 시점이 같은가? |
| P10 음악 · P11 동영상 | 실제 팟캐스트 앱 [AntennaPod의 PlaybackController](https://github.com/AntennaPod/AntennaPod/blob/3ba7f7d7caa931238bb46afd4deff78bab4e1af2/playback/service/src/main/java/de/danoeh/antennapod/playback/service/PlaybackController.java#L14-L40)는 비동기로 MediaController 연결을 요청하고 콜백에 전달한다. | 서비스 쪽 플레이어와 화면에서 사용하는 컨트롤러의 역할을 그려 보고 연결이 늦을 때 버튼 상태를 정한다. |
| P12 대화 | [Compose Samples의 Jetchat](https://github.com/android/compose-samples/blob/924e1b5587f54f1a8b48c39aee0f30c2f503f97d/Jetchat/app/src/main/java/com/example/compose/jetchat/conversation/Conversation.kt#L148-L211)은 목록 스크롤 상태와 선택한 미디어 정보를 서로 다른 방식으로 기억한다. | 화면 스크롤과 서버 답변의 마지막 수신 순번을 같은 수명으로 보관해도 되는가? 스트리밍 재연결은 이 예제의 검증 범위 밖이다. |

## TutorAtlas에서 가져오는 학습 방식

로컬 TutorAtlas의 기준 커밋은 `f27834f`다. [학습 경로](https://github.com/Jimmy-Jung/TutorAtlas/blob/f27834fec30735794e4a1cb228841d503ad27a2b/README.md#어디서-시작할까)에서 실습과 기초 지식 사이를 왕복하는 방식을 참고했다. AndroidAtlas에서는 돌아올 때 프로젝트 번호와 실습 단계를 함께 보여 준다.

[Swift 실습](https://github.com/Jimmy-Jung/TutorAtlas/blob/f27834fec30735794e4a1cb228841d503ad27a2b/practice/mobile/swift/README.md)과 [Kotlin 실습](https://github.com/Jimmy-Jung/TutorAtlas/blob/f27834fec30735794e4a1cb228841d503ad27a2b/practice/mobile/kotlin/README.md)은 같은 V4 서버의 답변 조각을 다룬다. [기존 Android 앱](https://github.com/Jimmy-Jung/TutorAtlas/blob/f27834fec30735794e4a1cb228841d503ad27a2b/practice/mobile/kotlin/src/main/java/MainActivity.kt#L20-L66)은 View를 사용한다. P12에서는 동일 입력과 순번을 유지해 Compose 구현과 비교한다. 서버 기동 전에도 중복·누락 판정부터 실습할 수 있다.
