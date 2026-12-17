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

## P08.3 저장본 없는 실패와 마지막 관측

[저장본 테스트](../../book/practice/p08/starter/steps/p08-3/CacheTest.kt)는 `WeatherCache`가 없어서 처음에 컴파일되지 않았다. 임시 Preferences DataStore로 실제 읽기와 쓰기를 연결했다. 이후 두 번째 조회를 추가하자 서울이 09:00의 18°C에 머물러 실패했다. 저장한 도시별로 두 번째 관측을 선택하도록 고친 뒤 기존 두 테스트와 새 테스트 두 개가 통과했다.

[가상 관측소 녹화](../../media/p08-cache.mp4)에서 도시 선택 전에 오프라인 실험을 켰다. [첫 서울 조회](../../book/assets/p08-empty.jpg)에는 기온과 시각이 없었다. 온라인 전환 후 09:00의 18°C가 나타났고 [다시 연결을 끊은 화면](../../book/assets/p08-cached.jpg)에도 두 값이 남았다. 부산에 저장본이 없는 것을 보고 서울로 돌아와 스위치를 끄자 [10:00의 20°C](../../book/assets/p08-new.jpg)가 표시됐다.

## P08.4 서울 갱신과 부산 저장본

[도시별 예약 이름 테스트](../../book/practice/p08/starter/steps/p08-4/RefreshTest.kt)에서 `workName` 참조가 실패한 뒤 요청 생성과 Worker를 연결했다. 완성본의 JVM 테스트 5개가 통과했다. 테스트가 이름을 확인하는 범위와 WorkManager가 실제로 유지한 작업 수를 구분했다.

[예약 장면](../../media/p08-work.mp4)에서 서울을 온라인으로 조회하고 갱신 예약을 세 번 눌렀다. [버튼의 3회와 서울 미완료 1건](../../book/assets/p08-unique.jpg)을 대조했다. 부산에서 기다리자 서울 작업이 0건으로 바뀌었다. 부산에서 오프라인 실험을 켜고 [부산 23°C, 09:10](../../book/assets/p08-cross.jpg) → 서울 20°C, 10:00 → 부산 23°C, 09:10을 확인했다. 앱을 강제 종료하고 다시 실행한 뒤 두 도시를 각각 선택해 스위치가 켜진 상태에서 같은 관측값과 시각을 UI 계층으로 재확인했다.

## 검증한 판본과 배포 경로

2026-12-17 macOS에서 1·2단계와 같은 프로젝트 설정과 AtlasPhone을 사용했다. Preferences DataStore 1.1.7과 WorkManager 2.10.5를 추가했다. Gradle로 빌드하고 adb로 설치했다. 촬영 직전 설치 경로의 base.apk와 빌드 APK의 SHA-256을 대조했다.

| 대상 | SHA-256 |
|---|---|
| 3단계 촬영 APK | `d5b68ae78091e76e68f6e61c957f6ca96656e1513ceafc1cf12b17298dfe8c6d` |
| 4단계 촬영 APK | `35e22d9f0c8cb617254417ff54d619e34e9c842233c39988155bbe363085e3ee` |
| 시작 ZIP | `a275419b21be573b754b67f1b40b3d4fc8a37a9cf2bd8724281e40a7b66f18f5` |
| 완성 ZIP | `220a16dc80906148dd0fe0821f1fb39858f73d64906aa81266163716e007b2e1` |

로컬 출판 결과에서 HTTP로 `downloads/p08/starter.zip`과 `solution.zip`을 받아 원본과 대조했다. 압축을 푼 두 앱에서 `:app:assembleDebug :app:testDebugUnitTest`가 성공했다. 시작본에는 단위 테스트가 없다. 같은 시작본에서 2단계 복원 명령을 적용하고 3단계와 4단계를 순서대로 빌드했다. 모듈의 Gradle 설정은 각 단계의 파일을 복사했다. 4단계 호출 한 줄을 넣은 뒤 완성본과 `app/src`, `app/build.gradle.kts`가 같았다. 촬영본, 재구성본, 완성 ZIP에서 만든 4단계 APK는 파일 자체의 해시가 달랐으나 압축 내부 항목 이름과 각 내용의 SHA-256은 모두 같았다.

3·4단계 기기 녹화는 구간 삭제 없이 720 × 1600, 24fps로 변환하고 마지막 화면을 3초 연장했다. 영상 길이는 19.875초와 25.042초다. Chrome에서 전체 진행 시간표의 0:00, 0:11, 0:33, 0:53과 각 실습 주소를 대조했다. 3단계로 이동해 배속으로 4단계까지 재생하며 한글 자막 파일 전환과 큐 로드, 접을 때 정지, 4단계 실습 이동을 확인했다. 원본과 UI 기록은 외장 작업 폴더의 `evidence/p08/compose`에 뒀다.

에이전트가 확인한 범위는 기기 네트워크가 연결된 에뮬레이터와 앱 안의 가상 관측표다. 실제 기상 서버 연결과 기기 통신 단절, 재부팅, 실기기 동작, Android Studio 직접 조작은 검증하지 않았다.

### 내려받은 두 앱의 독립 과제 대조

시작 ZIP을 4단계까지 수정한 APK와 완성 ZIP의 APK를 차례로 설치했다. 각각 설치 파일과 APK의 해시가 일치했다. 두 번 모두 실습 앱의 저장공간을 비우고 서울 갱신을 세 번 예약하자 ‘3회 누름’ 아래 서울 1건, 부산 0건이 표시됐다. 부산을 선택해 기다린 뒤 오프라인으로 부산 23°C와 09:10 → 서울 20°C와 10:00 → 부산 23°C와 09:10을 확인했다. Chrome에서는 3단계와 V10.4·V11.5, 4단계와 V14.4를 오가며 복귀 주소와 본문의 사진 3장·2장 로드를 확인했다.
