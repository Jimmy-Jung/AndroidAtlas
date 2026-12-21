---
# Author: 정준영 · Created: 2026-12-21
id: v17-4
title: 좌표 한 개가 빠지면 Rust는 무엇을 돌려줄까요?
summary: 두 획의 경계를 C++과 Rust로 계산하고, 실패한 호출이 출력에 남긴 값을 확인합니다.
applications: [p09-3]
related: [v17-2, v17-3, v17-5]
---

해에 그린 선의 시작점은 (184, 180)입니다. x만 남겨 `[184]`를 보낸다면 어떻게 될까요? 왼쪽 경계를 184로 바꿔도 될지, 이전 그림을 그대로 둬야 할지 먼저 정해 보세요. 이 예제에서는 **네 변을 모두 계산한 경우에만** 새 사각형을 씁니다.

## 두 획을 준비하기

[비교 예제](https://github.com/Jimmy-Jung/AndroidAtlas/tree/main/labs/ffi)는 옆 폴더의 [C++ 구현](https://github.com/Jimmy-Jung/AndroidAtlas/tree/main/labs/native/app/src/main/cpp)을 함께 빌드합니다. 저장소 전체를 받아 루트에서 시작하세요. 사진 일기 앱을 설치할 필요는 없습니다. `compare.cpp`의 숫자를 두 개씩 묶어 보세요.

```cpp
const float strokes[] = {184, 180, 226, 222, 296, 140, 540, 395, 620, 395, 620, 300};
```

앞의 세 점이 해, 뒤의 세 점이 돛입니다. 두 획을 감싸는 사각형의 왼쪽과 위쪽은 해에서, 오른쪽과 아래쪽은 돛에서 결정됩니다. 좌표 성분이 열두 개이므로 `count`에는 12를 넣습니다. 점 개수인 6을 넘겨도 계산은 성공합니다. 대신 돛을 취소한 결과가 나옵니다.

| 이번 입력 | 반환 코드 | 호출 후 출력 네 칸 |
|---|---|---|
| 앞의 여섯 성분 | 0 | 184, 140, 296, 222 |
| 열두 성분 | 0 | 184, 140, 620, 395 |
| 빈 배열 | 1 | 직전 두 획의 값 유지 |
| 184 하나 | 2 | 직전 두 획의 값 유지 |

## 값을 읽어도 되는 동안

Swift의 `withUnsafeBufferPointer` 안에서 받은 주소를 나중에 쓰려고 저장하면 수명 문제가 생깁니다. 여기서도 C++이 준비한 메모리를 Rust가 호출 중에만 빌립니다. 두 언어가 함수 인자를 주고받는 방식은 C ABI로 맞춥니다. `bounds.rs`에서 먼저 이 줄을 찾으세요.

```rust
let points = unsafe { std::slice::from_raw_parts(xy, count) };
```

길이와 포인터만으로는 실제로 읽을 수 있는 메모리의 크기를 알 수 없습니다. C++이 한 배열 안에 초기화된 성분을 충분히 준비하고 읽는 동안 바꾸지 않아야 합니다. Rust는 길이가 홀수이거나 지나치게 크면 2를 돌려줍니다. 빈 입력은 슬라이스를 만들기 전에 1로 처리합니다. 길이가 0이어도 이 함수로 슬라이스를 만들려면 올바르게 정렬된 널이 아닌 주소가 필요하기 때문입니다.

성공하면 지역 배열 `rect`에서 호출자가 마련한 네 칸으로 복사합니다. Rust에 넘긴 주소를 Rust가 해제하지 않습니다. 오류가 났을 때는 출력에 이전 값이 그대로 있습니다. **반환 코드부터 읽으세요.** 빈 입력에서 직전 경계를 다시 그리면 다 지운 선의 사각형이 남습니다.

## Android에서 두 구현 비교하기

Mac에서 NDK 27.0.12077973, Rust 1.98.1과 `aarch64-linux-android` 표준 라이브러리, arm64 Android 24 이상 한 대를 준비합니다. `ANDROID_NDK_HOME`은 NDK 버전 폴더, `OUTPUT_DIR`은 실습용 출력 폴더의 절대 경로로 지정하세요. `adb devices`에 여러 대가 나오면 각 adb 명령에 `-s`와 대상 일련번호를 넣습니다.

```bash
rustup target add aarch64-linux-android
labs/ffi/build.sh android
adb push "$OUTPUT_DIR/compare-arm64" /data/local/tmp/atlas-compare-arm64
adb shell /data/local/tmp/atlas-compare-arm64
```

첫 줄에 `checks passed`가 나오기 전까지는 시간을 비교하지 마세요. 검사가 멈추면 `verify`에서 처음 실패한 줄과 표의 길이를 대조하세요. 실행 형식 오류가 나면 `adb shell getprop ro.product.cpu.abi`로 `arm64-v8a`인지 확인합니다. 이 실행 파일은 네이티브 함수 두 개를 직접 부릅니다. [Kotlin에서 JNI를 거치는 단계](#book/v17-2)는 따로 연습합니다.

[Rust 슬라이스의 안전 조건](https://doc.rust-lang.org/std/slice/fn.from_raw_parts.html) · [NDK 도구로 빌드하기](https://developer.android.com/ndk/guides/other_build_systems) · [해와 돛에 표시하기로 돌아가기](#book/p09-3)
