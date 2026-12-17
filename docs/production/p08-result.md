<!-- Author: JunyoungJung · Created: 2026-12-17 -->

# P08 날씨 · 실행과 촬영 기록

[시작 코드](../../book/practice/p08/starter/) · [단계별 변경 파일](../../book/practice/p08/starter/steps/) · [촬영 계획](../../production/p08.toml) · [검수 목록](../../production/p08-release.json)

## P08.1 도시 직접 선택

[도시 전환 테스트](../../book/practice/p08/starter/steps/p08-1/WeatherTest.kt)가 부산을 조회할 때 실패했다. 기대값은 부산 23°C, 09:10인데 실제 값은 서울 18°C, 09:00이었다. [시작본 화면](../../book/assets/p08-bug.jpg)에서도 선택한 도시와 관측 도시가 달랐다. 가상 자료에서 선택한 도시와 일치하는 행을 찾도록 바꾸자 테스트가 통과했다. 수정 앱에서 [서울 → 부산 → 서울](../../media/p08-cities.mp4) 순으로 눌러 [부산 23°C, 09:10](../../book/assets/p08-busan.jpg)을 거쳐 서울 18°C, 09:00으로 돌아오는 것을 확인했다. 관측일은 모두 2026-12-17 한국 시각이다.

## P08.2 위치 요청 거절과 허용

[권한 결과 테스트](../../book/practice/p08/starter/steps/p08-2/NearbyTest.kt)는 거절 후에도 서울을 선택했을 때 실패했다. 허용 시에만 서울을 선택하도록 바꾸자 두 테스트 모두 통과했다. [시스템 창을 두 번 여는 녹화](../../media/p08-permit.mp4)에서 아래 순서로 확인했다.

| 입력 | 에뮬레이터 관찰 |
|---|---|
| 부산 → 위치로 선택 → Don’t allow | [위치 미허용과 부산 23°C, 09:10](../../book/assets/p08-kept.jpg) |
| 서울 → 부산 | 새 권한 창 없이 [서울 18°C, 09:00](../../book/assets/p08-manual.jpg)과 부산 23°C, 09:10 |
| 위치로 선택 → While using the app | [위치 허용과 서울 18°C, 09:00](../../book/assets/p08-granted.jpg) |
| 부산 | 위치 허용 안내 아래 부산 23°C, 09:10. 앱의 ACCESS_COARSE_LOCATION은 granted=true |

[대략적인 위치 권한](https://developer.android.com/develop/sensors-and-location/location/permissions)을 선언했다. [RequestPermission](https://developer.android.com/reference/kotlin/androidx/activity/result/contract/ActivityResultContracts.RequestPermission)의 결과는 허용 여부다. 이 앱이 허용 후 쓰는 서울은 고정한 실습 위치다. 기기 위치나 외부 날씨 서비스에 접근하지 않는다.

## 1·2단계 실행 환경과 대조

- 2026-12-17 macOS, Android Studio의 JBR 21.0.10, Gradle 9.5.0, AGP 9.3.3, Kotlin Compose 플러그인 2.2.10, Compose BOM 2026.02.01, compile SDK 36.1, target 36, min 28. 앱은 `org.androidatlas.weather` debug 1.0(1), 기기는 Android 16(API 36) AtlasPhone 에뮬레이터 1080 × 2400이다.
- 각 판본을 외장 작업 사본에서 Gradle로 빌드하고 adb로 설치해 기기의 APK와 대조했다. SHA-256은 시작본 `ffbab82631167f860e1895f32c7f95dd95388c3edfed9ceaa1d591b37d5d5f36`, 1단계 `3237acd0bfc2efd63d2479ad4b5e413d8bbc9bc0e700d2aa6e7382fea5bee29e`, 2단계 `023aa712e4b85fadcddaece2d7545959653461b5895b272890487053a221daaf`다.
- 2단계까지 출판한 시작 ZIP을 풀고 본문의 조회식 교체, Manifest 선언, Nearby 파일과 호출부 추가, 테스트 복사를 적용했다. 비교용 steps를 제외한 파일이 당시 완성 ZIP과 일치했다. 재구성본의 `:app:assembleDebug :app:testDebugUnitTest`가 통과했고 APK 해시가 촬영한 2단계와 같았다.
- 캡처 5장을 JPEG로 변환했다. 기기 녹화 2편은 자르지 않고 720 × 1600, 24fps로 변환해 마지막 화면을 3초 연장했다. 각 10.917초와 22.334초다. 외장 작업 폴더의 `evidence/p08/compose`에 원본과 해시를 남겼다.
- Chrome에서 1단계는 너비 1280픽셀, 2단계는 390픽셀로 열었다. 각 영상의 재생과 정지, 한글 자막 4구간과 9구간 로드, 첫 자막 표시, V10.1과 V14.1로 이동 후 원래 절로 복귀를 확인했다. 에이전트가 검수했다. 실기기, Studio 화면 조작, 별도 학습자의 재현은 확인하지 않았다.
