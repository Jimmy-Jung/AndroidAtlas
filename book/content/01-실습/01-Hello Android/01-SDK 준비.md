---
# Author: JunyoungJung · Created: 2026-12-17
id: p00-1
title: Studio가 사용할 SDK 확인하기
summary: Mac에서 Android Studio를 열고 첫 앱을 빌드할 SDK 플랫폼과 가상 기기에 필요한 도구를 확인합니다.
prerequisites: [v02-1]
related: [v01-1]
---

미리보기에 ‘안녕 AndroidAtlas’가 보이면 앱을 설치한 걸까요? Xcode에서 SwiftUI의 미리보기를 띄운 다음 시뮬레이터의 홈 화면에서 앱 아이콘을 찾아본다고 생각해 보세요. 미리보기만 보고 그 아이콘이 있을지 자신 있게 답하기는 어렵습니다. Android Studio에도 비슷한 상황이 있습니다.

첫 앱 **HelloAndroid**에는 인사말이 한 줄만 나옵니다. 그런데 앱을 완성하면 Android Studio의 미리보기에는 ‘안녕 Preview’가, 에뮬레이터에는 ‘안녕 AndroidAtlas’가 보일 겁니다. 일부러 두 이름을 다르게 넣어 보겠습니다. 어느 쪽 코드를 고쳐야 내 앱이 바뀌는지 눈으로 구별할 수 있으니까요. 마지막에는 디버거로 실행을 멈추고 화면을 그리는 함수가 실제로 받은 이름을 읽어 봅니다.

## 처음 설치한다면

Mac에 Android Studio가 있다면 바로 아래의 SDK Manager를 열어 보세요. 실습 화면은 이미 설치한 Android Studio Quail 2에서 시작합니다. 처음 설치하는 경우에는 먼저 다음 순서로 준비합니다.

1. Apple 메뉴에서 ‘이 Mac에 관하여’를 열어 칩 또는 프로세서를 확인합니다. [Android Studio 설치 안내](https://developer.android.com/studio/install?hl=ko)의 Mac 항목에서 운영체제와 에뮬레이터 실행 요건을 살펴보고, [다운로드 페이지](https://developer.android.com/studio?hl=ko)에서 자신의 Mac에 맞는 설치 파일을 받습니다.
2. 받은 DMG 파일을 열고 Android Studio를 응용 프로그램 폴더로 끌어 옮긴 뒤 실행합니다. 이전 설정을 가져올지 물어보면 처음 사용하는 경우 가져오지 않고 진행합니다.
3. 설정 마법사에서 기본 설치 항목과 저장 위치를 확인하고 사용할 구성요소의 라이선스를 검토합니다. 다운로드가 끝나면 완료 화면을 닫습니다. 도중에 멈췄다면 실패한 항목 이름과 오류를 먼저 확인해 두세요. 잠시 뒤 그 항목을 따로 찾아볼 수 있습니다.

## Mac에 설치된 플랫폼 찾기

시작 화면의 **More Actions → SDK Manager**를 엽니다. 프로젝트가 열려 있으면 상단 메뉴의 Tools → SDK Manager로 들어가세요. 같은 창을 두 경로로 열 수 있습니다.

![SDK Manager에서 SDK Platforms 탭의 API 수준과 설치 상태를 대조하는 화면](../../../assets/sdk.jpg)

영상에서 SDK Manager를 열었을 때는 아직 프로젝트를 만들기 전입니다. 맨 아래 API 36.1의 상태는 Update available입니다. 이 표시만으로 어떤 구성요소가 설치됐는지 알기는 어렵습니다. 실습에 쓴 Mac에서는 프로젝트 동기화를 마친 뒤 SDK 폴더에서 `platforms/android-36.1/android.jar`를 확인했습니다.

자신의 Studio에서 창 위쪽의 Android SDK Location을 읽어 보세요. Studio가 SDK를 찾는 Mac의 폴더입니다. 여러 개발 도구를 쓰다 보면 다른 폴더에 SDK를 받아 놓고도 여기서는 설치되지 않았다고 나올 수 있습니다. 이럴 때 기존 SDK를 지우기 전에 두 경로부터 대조하는 편이 좋습니다.

SDK Platforms 탭 아래에서 **Show Package Details**를 켜고 Android 16 항목을 펼쳐 보세요. 제공하는 시작 코드는 **API 36.1**로 컴파일합니다. API 36과 36.1이 함께 보이면 36.1에 해당하는 SDK Platform의 설치 여부를 확인합니다. 아직 System Image까지 고를 필요는 없습니다.

SDK Tools 탭으로 옮겨 Android SDK Build-Tools, Android SDK Platform-Tools, Android Emulator도 확인합니다. 빠진 항목은 선택한 뒤 Apply를 눌러 변경 내역을 확인하고 설치합니다.

이제 SDK Manager를 다시 열었을 때 필요한 항목의 설치 상태를 읽을 수 있나요? 아직 가상 휴대전화가 없어도 괜찮습니다. Mac에서 앱을 빌드할 때 쓰는 플랫폼을 먼저 준비했고, 휴대전화 안에서 부팅할 Android 이미지는 기기를 만들 때 고릅니다. 둘의 이름이 비슷해 헷갈리면 [OS와 SDK가 각각 하는 일](#book/v01-1)과 [SDK Manager의 세 가지 설치 항목](#book/v02-1)을 살펴보세요.

[새 프로젝트를 만들고 실행할 기기 고르기](#book/p00-2)
