<!-- 정준영 · 2026-12-21 -->

# RuntimeLab

한 번 누른 입력을 Compose와 기존 TextView가 함께 표시합니다. 화면을 닫았다 열 때, 회전할 때, 앱 프로세스가 교체될 때 무엇이 다시 만들어지는지 비교하는 작은 Android 프로젝트입니다.

1. Android Studio에서 이 폴더를 열고 Android SDK 36.1과 Gradle용 JDK 21을 준비합니다. 디버그 앱을 실행하고 Logcat에서 `tag:RuntimeLab`을 선택합니다.
2. **12 + 입력**을 한 번 누릅니다. 두 줄의 `12 + (1)`에서 1은 입력 횟수입니다. 같은 번호로 `tap → posted → call → return`을 찾습니다.
3. **화면 닫기 / 열기**를 두 번 누릅니다. 다시 보인 두 줄이 그대로인지, 한 번 더 입력하면 둘 다 `12 + (2)`로 바뀌는지 확인합니다.
4. 기기 한 대를 연결하고 이 폴더에서 `./gradlew :app:connectedDebugAndroidTest`를 실행합니다. Windows에서는 `gradlew.bat`을 사용합니다. [테스트 두 건](app/src/androidTest/java/org/androidatlas/runtime/InputTest.kt)은 화면 재연결과 Activity 재생성을 검사합니다.

[화면과 시스템 호출 코드](app/src/main/java/org/androidatlas/runtime/MainActivity.kt) · [프로세스 교체, 회전, Binder 추적 명령과 실행 결과](../../docs/production/runtime.md)
