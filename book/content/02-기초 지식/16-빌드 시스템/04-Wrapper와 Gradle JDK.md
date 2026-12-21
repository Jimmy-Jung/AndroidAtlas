---
# 작성자: 정준영 · 작성일: 2026-12-21
id: v16-1
title: 같은 프로젝트에서 Gradle과 JDK 버전 찾기
summary: 실행 버튼을 누르기 전에 Wrapper가 선택한 Gradle과 빌드를 실행하는 Java를 확인합니다.
applications: [p00-2]
related: [v16-2, v16-3]
---

동료와 같은 소스를 받았는데 내 터미널에서만 빌드가 멈춥니다. 둘 다 API 36 기기를 골랐습니다. 기기를 지우고 다시 만들면 해결될까요?

아직 기기에 앱을 보내지 않았습니다. 우선 빌드를 **어느 프로그램으로 시작했고 그 프로그램을 어떤 Java로 실행했는지** 대조해 봅시다.

## 빌드를 시작하는 세 파일

[FrameLab 소스](https://github.com/Jimmy-Jung/AndroidAtlas/tree/main/labs/graphics)는 교재의 별도 연습 프로젝트입니다. 저장소를 내려받고 `labs/graphics`에서 다음 두 명령을 실행하세요. 첫 실행에는 배포 파일과 의존성을 받을 네트워크 연결이 필요합니다.

```bash
./gradlew --version
./gradlew projects
```

첫 명령의 `Gradle`은 9.5.0입니다. 터미널에 설치한 `gradle`과 버전이 달라도 됩니다. `gradlew`가 실행하는 Wrapper는 `gradle/wrapper/gradle-wrapper.properties`의 `distributionUrl`에서 내려받을 배포판을 찾습니다. 옆의 `distributionSha256Sum`은 내려받은 배포 파일을 검증할 때 씁니다.

두 번째 명령은 `settings.gradle.kts`를 읽어 어떤 프로젝트를 함께 구성할지 정합니다.

```kotlin
rootProject.name = "FrameLab"
include(":app", ":inbox")
```

`:app`은 강의 목록을 띄우고 `:inbox`는 제목을 받습니다. Xcode의 두 타깃을 떠올리면 실행할 대상을 고르기 쉽습니다. 여기서는 두 하위 프로젝트가 각각 Android 앱 플러그인을 적용해서 APK도 둘입니다. `include`만으로 앱이 되거나 서로의 코드가 연결되지는 않습니다.

## Studio에서만 성공한다면

Studio 설정에서 **Build, Execution, Deployment → Build Tools → Gradle**을 열어 Gradle JDK를 찾으세요. 터미널의 `--version`에서는 `Launcher JVM`과 `Daemon JVM`을 대조합니다. 검증에 쓴 터미널은 Studio에 들어 있는 JBR 21.0.10으로 시작했고 데몬도 같은 JDK를 썼습니다.

`JAVA_HOME`을 바꿔도 데몬의 JVM 선택 기준을 별도로 지정한 프로젝트라면 다른 경로가 나올 수 있습니다. 이때는 `gradle/gradle-daemon-jvm.properties`와 `org.gradle.java.home` 설정도 살펴보세요. 두 환경에서 같은 Wrapper와 호환되는 JDK를 선택했으면 `./gradlew :inbox:assembleDebug`를 실행해 봅니다. `inbox/build/outputs/apk/debug`에 APK가 생기면 기기 없이도 빌드 단계까지 확인한 셈입니다.

[Gradle Wrapper](https://docs.gradle.org/9.5.0/userguide/gradle_wrapper.html) · [Android 빌드와 JDK](https://developer.android.com/build/jdks) · [P00 2단계로 돌아가기](#book/p00-2)
