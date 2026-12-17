<!-- Author: JunyoungJung · Created: 2026-12-17 -->

# P00 · Hello Android 파일럿 검증 기록

[처음부터 읽기](http://127.0.0.1:8786/#book/intro) · [실습 원고](../../book/content/01-실습/) · [촬영 계획](../../production/p00.toml) · [자료별 크기와 SHA-256](../../production/p00-release.json)

## 이번 판본에서 따라 할 수 있는 일

독자는 Android Studio에서 프로젝트를 만들거나 시작 ZIP을 연다. 세 줄을 바꾼 뒤 Compose Preview와 기기에서 다른 이름을 읽고, 실제 실행 인자를 디버거에서 확인한다. 마지막 과제는 새 앱의 화면과 프로세스 로그를 짝짓는 일이다.

| 단계 | 확인한 결과 | 촬영 범위와 해석 |
|---|---|---|
| [1. SDK](http://127.0.0.1:8786/#book/p00-1) | SDK Manager에서 API 36.1은 Update available이었다. 동기화 후 플랫폼의 `android.jar`를 확인했다. | 기존 Studio로 진행했다. SDK 경로가 달라 프로젝트의 로컬 설정을 Studio 기본 위치로 맞췄다. 첫 설치는 글과 공식 안내를 제공한다. |
| [2. 프로젝트와 기기](http://127.0.0.1:8786/#book/p00-2) | Empty Activity 템플릿으로 HelloAndroid를 생성했다. 동기화 후 툴바에 AtlasPhone과 app이 나타났다. | Studio에서 가상 기기의 프로필과 이미지 선택까지 기록했다. 실행에는 avdmanager로 따로 준비한 Pixel 6 기반 AtlasPhone을 썼다. |
| [3. Kotlin](http://127.0.0.1:8786/#book/p00-3) | MainActivity.kt 24행에 AndroidAtlas, 36행에 `안녕 $name`을 넣었다. | 첫 Run까지 미리보기의 인자는 Android였다. 4단계에서 45행을 Preview로 바꿨다. 두 소스의 나머지 파일은 같았다. |
| [4. 두 호출](http://127.0.0.1:8786/#book/p00-4) | 첫 실행과 Preview 갱신 후 기기에서 PID 7679와 ‘안녕 AndroidAtlas’를 확인했다. Studio 렌더링 이미지와 의미 트리에는 ‘안녕 Preview’가 나왔다. 재실행 후 PID 8035에서도 기기 문구는 같았다. | Studio의 Run과 Android CLI의 `android studio render-compose-preview`를 썼다. Split 조작은 글로 안내했다. Live Edit 설정은 별도로 확인하지 못했다. 이름이 같다는 사실만으로 자동 반영 여부를 판정할 수 없다. |
| [5. 디버깅](http://127.0.0.1:8786/#book/p00-5) | Debug에서 Greeting 36행, name 변수의 AndroidAtlas 값을 확인했다. 재개 후 Logcat의 package:mine 결과에 org.androidatlas.hello와 PID 8151이 나타났다. | 인사말은 기기 화면과 변수로 확인했다. Logcat은 실행 프로세스 대조에 썼다. |

**영상 읽는 법** · Studio 영상 6개는 실제 창을 일정 간격으로 캡처한 프레임에서 입력 전후와 확인 지점을 골라 편집했다. 시간 간격을 줄였으며 마우스 움직임과 키 입력 전체를 담지 않는다. [기기 영상](../../media/launch.mp4)은 Android screenrecord로 약 177초간 연속 녹화했다. 화면이 정지한 구간도 남겼다. 영상은 무음이며 각 장면에 한국어 WebVTT 자막이 있다. 실습과 관계없는 경로와 계정 표시가 보이지 않게 공개 화면을 잘랐다.

## 어떤 코드로 확인했나

- Android Studio Quail 2 2026.1.2, 빌드 AI-261.25134.95.2612.15822958, JBR 21.0.10, Gradle 데몬 요청 버전 21, Wrapper 9.5.0, AGP 9.3.3, Kotlin Compose 플러그인 2.2.10, Compose BOM 2026.02.01.
- compileSdk 36.1, targetSdk 36, minSdk 24. Android 16 에뮬레이터의 Studio 표시 버전은 API 36.1이며 ABI는 arm64-v8a다. 기본 앱 ID는 `org.androidatlas.hello`, 빌드 변형은 debug다.
- [시작본](../../book/practice/p00/starter/)과 [완성본](../../book/practice/p00/solution/)은 각각 외장 작업 사본에서 assembleDebug에 성공했다. 브라우저에서 받은 ZIP의 해시가 사이트의 파일과 같았다. 압축 해제 후 원본 파일과 실행 권한을 대조했다.
- Studio의 디버그 세션에서 만든 APK와 기기에서 조회한 base.apk의 해시는 달랐다. 원인은 확인하지 않았다. **완성 ZIP을 새 경로에 풀어 빌드하고 adb로 다시 설치한 검사**에서는 빌드한 APK와 설치된 base.apk의 SHA-256이 모두 `a1c3d80ed045fe55864d5b1e2bd6e26386d3bd51fa968f421991bee4b52f807d`였다. 재실행한 MainActivity에서 ‘안녕 AndroidAtlas’를 확인했다.
- 별도 작업 사본에서 시작본의 프로젝트 이름을 SecondHello로, 앱 ID를 `org.androidatlas.second`로 바꿨다. ‘반가워요 SecondAtlas’ 화면과 PID 8257의 앱 생성 로그를 확인했다. 제작자의 재현 시험이며 처음 읽는 학습자의 독립 수행 여부와 실기기 동작은 미확인이다.

## 리더와 자료 확인

Atlas 0.4.0에서 12개 절을 검사하고 정적 사이트를 빌드했다. 사진 8장, 영상 7개, 자막 7개, 두 프로젝트의 파일 78개를 검수 목록에 고정했다. 목록에 없는 작업 파일은 ZIP에 넣지 않는다. 수정 후에는 관련 장면과 빌드를 다시 확인한 뒤 목록을 갱신한다.

Chrome 데스크톱과 390×844, 844×390 뷰포트에서 영상 7개의 재생 시작, 해상도, 길이, 자막 로드와 가로 넘침 여부를 검사했다. 좁은 화면에서는 Enter로 접고 펼친 뒤 정지 여부를 확인했다. 기기 영상은 110초로 이동해 자막을 확인했다. ‘중단점’ 통합 검색, 기초 지식 모달, 본문에서 Kotlin 절로 이동한 뒤 응용 링크로 복귀, 새로 고침, 뒤로 가기, 코드 복사 완료 표시와 ZIP 다운로드를 확인했다. 모바일 브라우저 실기기 검사는 포함하지 않았다.

외장 작업 폴더의 `evidence/p00/compose/p00-1`부터 `p00-5`까지 각 폴더 안에 `2026-12-17-01/run.json`이 있다. 단계별 원본 경로와 해시, 앱 실행 결과, 판본별 식별값은 이 기록에서 대조할 수 있다. 원본 로그와 전체 화면은 리더에 싣지 않는다.
