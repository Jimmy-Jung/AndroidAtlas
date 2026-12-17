# iOS 개발자가 Android 실습에서 마주친 세 가지 질문

<!-- Author: JunyoungJung · Created: 2026-12-17 -->

2026-12-17에 Swift 또는 iOS 경험을 밝힌 개발자의 Stack Overflow 질문과 답변을 확인했다. 아래 관찰은 개인 사례다. 실습 제안은 교재에 적용할 아이디어이며, 기술 설명은 공식 문서와 실제 샘플로 검증해야 한다.

## Android Studio에서 왜 import가 회색으로 바뀌었을까?

[2019년 질문 원문](https://stackoverflow.com/questions/56838002/kotlin-android-studio-unused-import-directive)에서 독자는 교재가 Java를 선택하라고 안내했지만 예제는 Kotlin처럼 보여 교재의 오류를 의심했다. 답변자는 두 화면을 비교해 `View`와 `Intent`를 쓰던 코드가 사라진 지점을 짚었다.

**실습 제안** — 프로젝트 생성 화면에는 선택한 템플릿을, 편집 화면에는 실제 파일 경로를 표시한다. 짧은 영상에서 마지막 사용처를 지웠다가 복구하고, 독자가 미사용 표시와 빌드 실패를 어디에서 구별할지 보여준다. 촬영할 때는 현재 버전에서 표시 방식부터 확인한다.

## Kotlin의 data class를 대입하면 Swift의 struct처럼 복사될까?

[2023년 질문 원문](https://stackoverflow.com/questions/75916106/are-kotlin-data-classes-value-types-or-reference-type)에서 Swift 개발자는 Kotlin의 `data class`가 값 타입처럼 보인다며 일반 클래스와 어떤 차이가 있는지 물었다.

**실습 제안** — 메모를 편집한 뒤 취소했는데 원본 제목까지 바뀌는 상황으로 시작한다. 편집본을 대입한 경우와 `copy()`로 만든 경우에 원본 제목을 예측하고 디버거에서 비교한다. 이어 메모 안의 가변 태그 목록을 수정해 어느 범위까지 복사됐는지 확인한다.

## SwiftUI의 @Binding처럼 자식에게 상태를 넘겨도 될까?

[2024년 질문 원문](https://stackoverflow.com/questions/79231552/is-it-ok-to-pass-mutablestatet-as-parameter-to-a-composable)에서 SwiftUI 앱을 Android로 옮기던 개발자는 값마다 콜백을 작성하는 일이 번거로워 `MutableState`를 자식에게 직접 전달했다. 스위치가 두 방식 모두에서 동작하자 선택 기준을 물었다.

**실습 제안** — 부모 화면에 요약 문구를, 자식에 스위치를 둔다. 스위치를 누른 순간부터 부모가 변경 요청을 받고 새 값을 화면에 전달할 때까지 따라간다. 다음 과제에서는 부모가 변경을 거절하는 조건을 추가하고 스위치와 문구가 일치하는지 확인한다.

## 해석 범위

영어권 한 사이트에서 서로 다른 질문을 한 건씩 골랐다. 어떤 문제가 더 흔한지는 알 수 없다. 특히 2019년 사례는 당시 메뉴를 재현하는 근거로 쓰기 어렵다. 교재와 독자의 화면이 달라졌을 때 무엇을 대조할지 설계하는 데 활용한다.
