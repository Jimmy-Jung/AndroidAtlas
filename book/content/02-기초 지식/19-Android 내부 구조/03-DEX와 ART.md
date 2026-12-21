---
# Author: 정준영 · Created: 2026-12-21
id: v05-3
title: 버튼을 누를 때마다 코드를 컴파일할까요
summary: APK의 DEX에서 입력 함수를 찾고 실행 중 컴파일과 메모리 회수의 조건을 구별합니다.
applications: [p05-3]
---

[메모 편집 화면](#book/p05-3)을 처음 열 때 잠깐 멈췄다가 두 번째에는 곧바로 열렸습니다. 첫 실행에서 모든 함수를 기계어로 번역한 걸까요? 파일을 읽어 둔 효과나 화면을 처음 구성하는 비용도 있습니다. 어느 설명이 맞는지 알려면 먼저 설치 파일과 실행 중인 프로세스에서 확인할 수 있는 것을 나눠 봐야 합니다.

## APK 안에서 버튼의 함수를 찾기

[RuntimeLab](https://github.com/Jimmy-Jung/AndroidAtlas/tree/main/labs/runtime)를 Android Studio에서 열어 디버그 APK를 빌드합니다. `app/build/outputs/apk/debug/app-debug.apk`를 APK Analyzer에서 열고 `classes.dex` 또는 번호가 붙은 다른 DEX 파일에서 `org.androidatlas.runtime.InputFragment`를 찾으세요. `acceptInput`이 ‘12 + 입력’ 버튼의 클릭을 처리합니다. 명령줄로 같은 파일을 보려면 SDK Build Tools의 `dexdump`를 사용하세요.

```sh
dexdump -l plain app/build/outputs/apk/debug/app-debug.apk | grep -E 'InputFragment;|acceptInput'
```

검증한 디버그 APK에서 `Lorg/androidatlas/runtime/InputFragment;`와 `acceptInput`을 찾았습니다. 찾지 못했다면 앱 APK와 테스트 APK를 구분하고, 이름이 바뀔 수 있는 축소 빌드 대신 디버그 빌드를 열었는지 확인하세요.

Swift를 빌드하며 기기용 기계어를 떠올렸다면 이 단계가 낯설 수 있습니다. 여기서 확인한 DEX에는 Android 런타임인 ART가 읽는 바이트코드가 들어 있습니다. 함수 이름이 남았다는 사실로 실행 방식까지 판정할 수는 없습니다.

## 한 번의 탭에서 가능한 일

| 구분 | 관여할 수 있는 조건 |
| --- | --- |
| 해석 실행 | 해당 코드의 컴파일된 버전을 쓰지 않고 런타임이 명령을 읽어 실행합니다. |
| JIT | 실행 중 자주 쓰이는 코드 등을 런타임이 골라 기계어로 컴파일할 수 있습니다. |
| AOT | 설치나 이후 최적화 과정에서 프로필 등을 바탕으로 미리 컴파일한 코드를 쓸 수 있습니다. |
| GC | 관리 힙의 할당과 여유 공간 등에 따라 더 이상 도달할 수 없는 객체의 메모리를 회수합니다. |

‘12 + 입력’을 한 번 누르고 Logcat의 `tap #1`과 `return #1`을 찾습니다. 앱 코드는 그 사이에 메인 큐로 작업을 보내고 시스템에 프로세스 목록을 요청합니다. 이 두 로그가 멀리 떨어져 있다고 해서 JIT나 GC가 일어났다고 말할 근거는 없습니다. [메인 큐에 들어간 작업](#book/v09-1)을 먼저 분리하고, GC를 의심한다면 같은 구간의 런타임 추적에서 실제 GC 이벤트와 정지 시간을 확인해야 합니다.

[ART의 실행 방식](https://source.android.com/docs/core/runtime) · [JIT와 프로필](https://source.android.com/docs/core/runtime/jit-compiler) · [P05 편집 화면으로 돌아가기](#book/p05-3)
