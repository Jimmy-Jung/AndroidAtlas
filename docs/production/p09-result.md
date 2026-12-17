<!-- Author: JunyoungJung · Created: 2026-12-17 -->

# P09 사진 일기 · 실행과 촬영 기록

[시작 코드](../../book/practice/p09/starter/) · [사진 보존 시점의 소스](../../book/practice/p09/starter/steps/p09-2/) · [촬영 계획](../../production/p09.toml) · [검수 파일](../../production/p09-release.json)

## P09.1 선택과 취소

직접 만든 [배 그림](../../book/practice/p09/starter/atlas-boat.png)은 1080 × 720이다. 해의 중심은 (240, 180)이고 흰 돛과 빨간 돛 사이에는 짙은 색 돛대가 있다. 가상 기기의 Pictures에 이 그림을 복사하고 미디어 스캔을 요청했다.

| 판본 | 관찰 | 근거 |
|---|---|---|
| 시작 | 선택한 배가 보였다. 다시 선택하고 뒤로 가면 ‘선택을 취소했습니다.’ 아래에 빈 사진 칸이 생겼다. | [취소 전 사진이 사라진 화면](../../book/assets/p09-bug.jpg) |
| 1단계 | Diary.pick에서 null을 받으면 기존 상태를 복사하도록 바꿨다. 같은 입력에서 ‘선택을 취소했습니다.’ 아래에 배가 남았다. | [화면](../../book/assets/p09-cancel.jpg) · [첫 선택부터 두 번째 취소까지](../../media/p09-choose.mp4) |

## P09.2 복사본을 읽을 수 없을 때

1. 사진을 고른 직후 debug 앱의 `no_backup/diary.png`는 28,866바이트였다. `am force-stop` 이후 같은 앱을 시작하자 [보관한 사진을 열었다는 문구](../../book/assets/p09-restored.jpg)와 해, 두 돛이 보였다.
2. 앱을 중지하고 `run-as`로 해당 파일만 0바이트로 덮었다. 재실행하자 [손상 가능성과 다시 선택 안내](../../book/assets/p09-broken.jpg)가 나왔다.
3. 다시 선택으로 [배 사진을 골랐다](../../book/assets/p09-fixed.jpg). 복사본은 다시 28,866바이트가 됐고 한 번 더 중지하고 열어도 두 돛이 남았다. [선택부터 복구 후 재실행까지](../../media/p09-keep.mp4)는 한 번의 기기 녹화다. 터미널에서 조작한 시점은 자막으로 표시했다.

## 판본 대조와 확인 범위

- 2026-12-17에 JBR 21.0.10, Gradle Wrapper 9.5.0, AGP 9.3.3, Kotlin Compose 플러그인 2.2.10, Compose BOM 2026.02.01을 사용했다. compile SDK 36.1, target SDK 36, min SDK 28이며 버전은 `org.androidatlas.diary` debug 1.0(1)이다. Android 16(API 36) AtlasPhone 에뮬레이터 1080 × 2400에 adb로 설치했다.
- [테스트](../../book/practice/p09/starter/steps/p09-2/DiaryTest.kt)에서 취소 시 사진이 사라지는 실패와 읽기 권한 예외가 처리되지 않는 실패를 각각 확인했다. 수정 뒤 복구 테스트까지 3건 모두 통과했다. 실제 파일 손상은 기기에서, 권한 예외는 JVM에서 재현했다.
- 교재 출판 함수가 만든 시작 ZIP과 완성 ZIP을 풀어 파일별로 대조했다. 시작본에 본문의 한 줄 교체와 두 소스, 테스트를 적용하자 2단계 완성본과 일치했다. 이때 시작본에만 있는 학습용 `steps` 폴더는 비교에서 제외했다. 두 프로젝트에서 `:app:assembleDebug :app:testDebugUnitTest`를 실행했다.
- 촬영한 2단계 APK와 설치본 SHA-256은 `9e8ea11255e3ece6cde633124231180bd29647adcdc79079450f0008eceb7acd`였다. ZIP에서 다시 빌드한 APK는 촬영본과 `classes3.dex`가 달랐다. 시작본에서 재구성한 APK, 완성 ZIP 빌드와 재설치한 앱은 모두 `4a669a6456d66e58e5650104b6d3e08fef64102c391bceb372bf0274e60d5110`였다. 이 설치본에서도 복원, 취소, 손상, 재선택, 재실행 순으로 화면을 다시 확인했다.
- 사진 5장은 기기 캡처를 JPEG로 변환했다. 두 녹화는 장면을 자르지 않고 720 × 1600, 24fps로 변환하고 마지막 화면을 3초 더 유지했다. 영상 길이는 각각 12.04초와 22.25초다. 한글 자막 5구간과 9구간, 마지막 프레임을 대조했다. 원본과 해시 기록은 외장 작업 폴더의 `evidence/p09/compose`에 보관했다.
- Atlas 검사와 출판 함수에서 1·2단계의 사진, 영상, 코드, 세 지식 장의 양방향 연결을 확인했다. Android Studio 조작, 실기기, 다른 사진 제공자와 별도 학습자 검수는 이 두 단계의 관찰에 포함하지 않았다.

## P09.3 사진 위의 획

[3단계의 소스](../../book/practice/p09/starter/steps/p09-3/)를 2단계 위에 적용했다. 2026-12-17에 같은 앱 ID, 빌드 설정과 AtlasPhone 가상 기기에서 확인했다. 실습은 macOS의 Gradle Wrapper와 adb를 사용했다.

1. 해를 가로질러 손가락 이동을 입력하니 보라색 선과 1획이 나타났다. 되돌리기로 0획을 만든 뒤 기준 획을 두 번 눌렀다. [해의 체크와 흰 돛의 꺾은선](../../book/assets/p09-two.jpg)이 함께 나타났다.
2. 되돌리기를 한 번 누르자 [해에 체크만 남았다](../../book/assets/p09-one.jpg). [기기 녹화](../../media/p09-draw.mp4)에는 첫 자유 입력부터 이 상태까지 담았다. 강제 종료하고 다시 열자 [0획과 보관한 배](../../book/assets/p09-lost.jpg)가 나타났다.
3. 촬영한 3단계 debug APK와 설치본 SHA-256은 `cbf5e2066a10f1ccc2983388f97d4f4bd48b41ec6e33c199cabe5a25e53734d5`로 일치했다.

## P09.4 다른 크기에서 다시 열기

[4단계의 변경 파일](../../book/practice/p09/starter/steps/p09-4/)에 독립 과제의 Kotlin 풀이를 더했다. [한 번의 기기 녹화](../../media/p09-restore.mp4)에 아래 조작을 순서대로 담았다. 강제 종료와 표시 크기 변경은 터미널에서 실행했다.

| 입력 | 관찰 |
| --- | --- |
| 1080 × 2400, 기준 획 두 번 | [2획의 녹색 경계](../../book/assets/p09-both.jpg)가 해와 흰 돛에 걸쳤다. |
| 되돌리기 한 번 | [1획의 경계](../../book/assets/p09-before.jpg)가 해 안으로 줄었다. `no_backup`의 PNG는 28,866바이트, 획 파일은 64바이트였다. |
| `am force-stop`, `wm size 900x1520`, 앱 실행 | [화면의 위 여백이 줄어도 체크와 경계가 해 안에 남았다](../../book/assets/p09-after.jpg). 흰 돛은 비어 있었다. |
| 한 번 더 되돌리기 | [0획이 되자 체크와 사각형이 모두 사라졌다](../../book/assets/p09-empty.jpg). 한 번 더 강제 종료하고 다시 연 뒤에도 0획이었다. 기기의 크기 설정을 기본값으로 돌렸다. |

촬영한 4단계 과제 포함 debug APK와 설치본 SHA-256은 `287d6e13aed722101d0c094a7ce6d786856e73426926895e51319ad88ed36d82`였다. 두 녹화는 자르지 않고 720 × 1600, 24fps로 변환하고 마지막 화면을 2초 연장했다. 길이는 각각 15.54초와 16.46초다. 초별 화면과 한글 자막 7구간, 8구간을 대조했다. 크기를 바꾼 구간은 녹화 해상도 안에 기기 전체 화면이 들어가도록 위아래에 검은 여백이 생겼다. 원본과 공개본의 해시는 외장 작업 경로의 `evidence/p09/compose` 아래에 남겼다.

### 소스와 원고 재현

- 좌표 변환, 되돌리기, 사진을 구분하는 획 파일, 경계 계산 순으로 새 검사가 구현 전 참조 오류로 실패하고 구현 뒤 통과하는 것을 확인했다. 입력과 기대값은 [좌표와 획 검사](../../book/practice/p09/starter/steps/p09-3/InkTest.kt), [획 파일 검사](../../book/practice/p09/starter/steps/p09-4/InkFileTest.kt), [사각형 검사](../../book/practice/p09/solution/app/src/test/java/org/androidatlas/diary/BoundsTest.kt)에 있다.
- 시작본 사본에 각 단계 파일을 차례로 적용하고 `:app:assembleDebug :app:testDebugUnitTest`를 실행했다. 3단계 5건과 4단계 6건이 통과했다. 출판된 원고의 사각형 코드와 테스트를 적용한 뒤 모든 Kotlin 파일이 완성본과 일치했고 7건이 통과했다.
- 출판 함수가 만든 두 ZIP 안의 파일명과 바이트를 각각 대조했다. 촬영 계획, 원고 인용, V12.1·V12.2·V07.2와 3단계, V06.2와 4단계의 양방향 연결을 검사했다. 기초 지식의 변환과 제스처, View 관련 설명은 [그리기](https://developer.android.com/develop/ui/compose/graphics/draw/overview), [포인터 입력](https://developer.android.com/develop/ui/compose/touch-input/pointer-input/understand-gestures), [커스텀 View](https://developer.android.com/develop/ui/views/layout/custom-views/custom-drawing) 문서와 대조했다.
- 화면 크기 변경은 한 에뮬레이터의 표시 크기를 변경한 실험이다. 실기기, 스타일러스, 여러 손가락 입력, 대량 필기 성능은 검사하지 않았다.
