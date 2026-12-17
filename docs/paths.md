<!-- Author: JunyoungJung · Created: 2026-12-17 -->

# AndroidAtlas 지식맵과 학습 경로

[설계 안내](../README.md) · [20권 상세 목차](volumes.md) · [실습 목록](projects.md) · [iOS 비교](ios.md)

## 첫 화면에서 보는 두 가지 흐름

**앱이 움직이는 순서**를 먼저 본다. P04에서 할 일 한 건을 완료한다고 상상해 보자.

```text
Studio에서 실행 → Gradle 빌드 → 기기에 설치 → Activity가 첫 화면을 열기
 V02              V16           V01            V06
                                                   ↓
  화면에 남은 개수 표시 ← 상태를 관찰 ← 목록 저장 ← 완료 버튼 탭
     V07·V08             V09·V15        V11       V07·V08
          │                                          ↑
          └──────────── 다른 항목을 눌러 다시 확인 ────────┘
```

**학습 순서**는 아래와 같다. 이 그림의 화살표는 추천 진행 순서다. 권별로 먼저 읽을 장은 [통독 전 안내](volumes.md), 실습마다 필요한 최소 지식은 [프로젝트별 ‘먼저’](projects.md)에 표시했다.

```text
전체 지도 → P00 첫 실행 → P01~03 한 화면 → P04~06 기록과 저장
                                                 ↓
 P13 통합과 출시 연습 ← P10~12 재생과 대화 ← P07~09 외부 데이터

각 실습   결과 예측 → 코드 변경 → 실행과 관찰 → 스스로 변형하기
                         ↑           │                 │
                         │      예상과 달랐을 때       성공하면 다음 실습
                         └── 개념·비교·오류 원인 확인
```

## 처음 시작한다면

| 지금 할 일 | 읽을 범위 | 다음에 직접 확인할 것 |
|---|---|---|
| 전체 그림 살펴보기 | [V01.1 Android OS·SDK·Jetpack의 역할](volumes.md#v01-1) | OS, SDK, 앱 코드 가운데 내가 수정할 곳 찾기 |
| [P00 Hello Android](projects.md#p00) 1~2단계 | [V02.1](volumes.md#v02-1) · [V02.2](volumes.md#v02-2) · [V02.3](volumes.md#v02-3) | 설치 기기와 실행 구성을 고르고 동기화 완료 표시 찾기 |
| P00 3~4단계 | [V03.1](volumes.md#v03-1) · [V08.1](volumes.md#v08-1) | Kotlin 함수의 문자열 인자만 바꿔 Preview와 Run 비교 |
| P00 5단계 | [V02.4 중단점·변수·Logcat·스택 읽기](volumes.md#v02-4) | Debug에서 실제 인자 확인 후 안내 없이 두 번째 프로젝트 실행 |
| [P01 프로필 카드](projects.md#p01) | [V06.1](volumes.md#v06-1) · [V08.1](volumes.md#v08-1) | 큰 글자 환경에서 소개와 연락처가 모두 읽히는지 확인 |

**막혔을 때 돌아가는 예** · [P02 계산기](projects.md#p02) 3단계에서 숫자를 입력한 뒤 기기를 돌린다. 초기화가 보이면 [V06.2 생명주기 콜백·구성 변경·저장 상태](volumes.md#v06-2)에서 Activity가 다시 생성됐는지 확인한다. [V08.2 상태 읽기·재구성·remember와 rememberSaveable](volumes.md#v08-2)에서 입력값의 유지 범위를 정하고 [P02의 3단계](projects.md#p02-3)로 돌아와 같은 입력을 반복한다. 재생성 없이 회전한 환경에서는 회전만으로 복원 여부를 판정하지 않는다.

## 목표에 따라 들어가기

| 목표 | 순서 | 다음 단계로 넘어갈 조건 |
|---|---|---|
| Android 앱을 처음부터 만들기 | P00부터 P13까지 [본편 6장](02_plan.md) 순서. 첫 회에는 기본 구현에 집중 | 각 독립 과제를 예제와 다른 입력으로 해결한다. |
| Java·XML 앱 유지보수 | [V03.1](volumes.md#v03-1) · [V04.1](volumes.md#v04-1) · [V04.2](volumes.md#v04-2) · [V06.1](volumes.md#v06-1) · [V07.1](volumes.md#v07-1) → [P02 계산기](projects.md#p02)의 두 XML 구현 → [V07.3](volumes.md#v07-3) · [V07.4](volumes.md#v07-4) · [V07.5](volumes.md#v07-5) → [P04 할 일](projects.md#p04) | 클릭 처리와 목록 갱신 경로를 찾고 기존 화면 일부를 Compose로 바꾼다. |
| 네트워크와 동시성 | [V09.1](volumes.md#v09-1) · [V09.2](volumes.md#v09-2) · [V09.3](volumes.md#v09-3) · [V10.1](volumes.md#v10-1) → [P07 도서 검색](projects.md#p07) → [V09.4](volumes.md#v09-4) · [V09.5](volumes.md#v09-5) · [V10.5](volumes.md#v10-5) → [P12 AI 채팅](projects.md#p12) | 같은 검색어의 순서 역전과 같은 턴의 중복을 각각 막는다. |
| 미디어와 그래픽 | [V06.2](volumes.md#v06-2) · [V12.1](volumes.md#v12-1) · [V12.2](volumes.md#v12-2) → [P09 사진 일기](projects.md#p09) → [V14.2](volumes.md#v14-2) · [V13.1](volumes.md#v13-1) · [V13.2](volumes.md#v13-2) → [P10 음악 플레이어](projects.md#p10) → [P11 동영상 플레이어](projects.md#p11) | 백그라운드 재생과 영상 출력 전환 시 각각 유지할 자원을 설명한다. |
| 네이티브와 성능 | [V04.5](volumes.md#v04-5) · [V16.2](volumes.md#v16-2) · [V17.1](volumes.md#v17-1) · [V17.2](volumes.md#v17-2) → P02의 C++ 실험 → [V17.3](volumes.md#v17-3) · [V17.4](volumes.md#v17-4) · [V17.5](volumes.md#v17-5) → P09의 획 경계 실험 → [V19 성능과 장애 분석](volumes.md#v19) | ABI 불일치와 계산 오류를 구분하고 호출 비용을 재현 가능한 조건에서 비교한다. |
| 기능 통합 | [P13 학습 앱](projects.md#p13)의 ‘먼저’를 점검한다. 저장은 P05, 늦은 응답은 P07, 재생은 P11, 중지는 P12로 돌아간다. | 독립 앱을 가져오지 않고 새 강의에 대한 인수 시나리오를 통과한다. |

다른 경로에서 중간에 합류할 때는 해당 프로젝트의 **먼저** 항목으로 부족한 개념을 보충한다. 예를 들어 네트워크 경로에서 Compose 목록을 처음 만났다면 [V08.4 목록 키·화면 이동·적응형 UI와 접근성](volumes.md#v08-4)을 펼친다.

## 20권을 모두 읽는 순서

권 번호는 분야를 찾기 위한 주소다. 아래 순서는 선수 지식을 먼저 만나도록 배치했다. 같은 행도 왼쪽에서 오른쪽으로 읽는다.

| 단계 | 지식 교재 | 단계별 확인 |
|---|---|---|
| 1. 실행 환경 | [V01 Android 개관](volumes.md#v01) → [V02 Android Studio](volumes.md#v02) → [V03 Kotlin](volumes.md#v03) | 설치한 앱의 진입점에서 멈추고 바꾼 문자열을 확인한다. |
| 2. 화면과 수명 | [V06 Android 프레임워크](volumes.md#v06) → [V08 Jetpack Compose](volumes.md#v08) → [V18 테스트](volumes.md#v18) | 화면이 다시 그려질 때와 새 Activity가 만들어질 때를 구별한다. |
| 3. 기존 코드와 실행 원리 | [V04 Java와 JVM](volumes.md#v04) → [V07 View와 XML](volumes.md#v07) → [V05 Android 내부 구조](volumes.md#v05) → [V16 빌드 시스템](volumes.md#v16) | XML의 클릭부터 Java 리스너와 Kotlin 호출까지 추적하고 설치한 변형을 식별한다. |
| 4. 데이터와 앱 구조 | [V09 동시성과 반응형 처리](volumes.md#v09) → [V11 저장과 데이터](volumes.md#v11) → [V10 네트워크](volumes.md#v10) → [V15 앱 설계](volumes.md#v15) | 입력이 바뀔 때 늦은 응답과 저장소 관찰이 화면에 주는 영향을 설명한다. |
| 5. 기기와 미디어 | [V14 시스템 연동](volumes.md#v14) → [V12 그래픽과 렌더링](volumes.md#v12) → [V13 미디어](volumes.md#v13) → [V17 네이티브 개발](volumes.md#v17) | 사진 좌표, 영상 출력, 네이티브 버퍼를 누가 소유하는지 그린다. |
| 6. 측정과 출시 | [V19 성능과 장애 분석](volumes.md#v19) → [V20 보안과 배포](volumes.md#v20) | 재현 조건을 고정해 성능을 측정하고 출시 후보와 실제 게시를 구분한다. |

## 프로젝트별 선수 지식 한눈에 보기

장 번호를 누르면 해당 장과 다시 적용할 프로젝트가 함께 나온다. **시작 전**에는 읽고 설명할 수 있어야 하는 장, **만들면서**에는 첫 구현에서 열어 볼 장이 있다. 비교판과 심화 실험은 각 프로젝트 하단에 둔다.

| 시작 지점 | 시작 전 | 만들면서 |
|---|---|---|
| [P00 Hello Android](projects.md#p00) | [V01.1](volumes.md#v01-1) | [V02.1](volumes.md#v02-1) · [V02.2](volumes.md#v02-2) · [V02.3](volumes.md#v02-3) · [V02.4](volumes.md#v02-4) · [V03.1](volumes.md#v03-1) · [V08.1](volumes.md#v08-1) |
| [P01 프로필 카드](projects.md#p01) | [V02.3](volumes.md#v02-3) · [V03.1](volumes.md#v03-1) | [V08.1](volumes.md#v08-1) · [V01.2](volumes.md#v01-2) · [V06.1](volumes.md#v06-1) |
| [P02 계산기](projects.md#p02) | [V03.1](volumes.md#v03-1) · [V08.1](volumes.md#v08-1) | [V03.2](volumes.md#v03-2) · [V03.3](volumes.md#v03-3) · [V08.2](volumes.md#v08-2) · [V08.3](volumes.md#v08-3) · [V06.2](volumes.md#v06-2) · [V18.1](volumes.md#v18-1) |
| [P03 단위 변환기](projects.md#p03) | [V03.1](volumes.md#v03-1) · [V08.1](volumes.md#v08-1) | [V03.2](volumes.md#v03-2) · [V08.3](volumes.md#v08-3) · [V18.1](volumes.md#v18-1) |
| [P04 할 일](projects.md#p04) | [V03.3](volumes.md#v03-3) · [V08.3](volumes.md#v08-3) | [V03.4](volumes.md#v03-4) · [V08.4](volumes.md#v08-4) · [V06.2](volumes.md#v06-2) · [V15.1](volumes.md#v15-1) · [V09.2](volumes.md#v09-2) · [V09.3](volumes.md#v09-3) · [V11.4](volumes.md#v11-4) |
| [P05 메모장](projects.md#p05) | [V03.4](volumes.md#v03-4) · [V08.3](volumes.md#v08-3) · [V06.2](volumes.md#v06-2) | [V11.2](volumes.md#v11-2) · [V11.3](volumes.md#v11-3) · [V11.4](volumes.md#v11-4) · [V09.3](volumes.md#v09-3) · [V06.4](volumes.md#v06-4) |
| [P06 가계부](projects.md#p06) | [V11.3](volumes.md#v11-3) · [V11.4](volumes.md#v11-4) · [V03.3](volumes.md#v03-3) | [V11.4](volumes.md#v11-4) · [V15.2](volumes.md#v15-2) · [V18.2](volumes.md#v18-2) |
| [P07 도서 검색](projects.md#p07) | [V03.4](volumes.md#v03-4) · [V08.4](volumes.md#v08-4) · [V09.2](volumes.md#v09-2) | [V10.1](volumes.md#v10-1) · [V10.2](volumes.md#v10-2) · [V10.3](volumes.md#v10-3) · [V09.3](volumes.md#v09-3) · [V18.2](volumes.md#v18-2) |
| [P08 날씨](projects.md#p08) | [V10.1](volumes.md#v10-1) · [V09.2](volumes.md#v09-2) · [V11.4](volumes.md#v11-4) | [V14.1](volumes.md#v14-1) · [V10.4](volumes.md#v10-4) · [V11.5](volumes.md#v11-5) · [V14.4](volumes.md#v14-4) |
| [P09 사진 일기](projects.md#p09) | [V06.2](volumes.md#v06-2) · [V08.3](volumes.md#v08-3) · [V11.1](volumes.md#v11-1) | [V06.3](volumes.md#v06-3) · [V14.1](volumes.md#v14-1) · [V12.1](volumes.md#v12-1) · [V12.2](volumes.md#v12-2) · [V07.2](volumes.md#v07-2) |
| [P10 음악 플레이어](projects.md#p10) | [V06.2](volumes.md#v06-2) · [V09.2](volumes.md#v09-2) · [V14.2](volumes.md#v14-2) | [V13.1](volumes.md#v13-1) · [V13.2](volumes.md#v13-2) · [V13.3](volumes.md#v13-3) · [V14.3](volumes.md#v14-3) |
| [P11 동영상 플레이어](projects.md#p11) | [V13.1](volumes.md#v13-1) · [V13.2](volumes.md#v13-2) · [V06.5](volumes.md#v06-5) | [V12.5](volumes.md#v12-5) · [V13.4](volumes.md#v13-4) · [V06.2](volumes.md#v06-2) · [V11.2](volumes.md#v11-2) |
| [P12 AI 채팅](projects.md#p12) | [V09.2](volumes.md#v09-2) · [V09.3](volumes.md#v09-3) · [V10.1](volumes.md#v10-1) | [V10.5](volumes.md#v10-5) · [V09.4](volumes.md#v09-4) · [V08.5](volumes.md#v08-5) · [V18.2](volumes.md#v18-2) |
| [P13 학습 앱](projects.md#p13) | [V08.4](volumes.md#v08-4) · [V10.5](volumes.md#v10-5) · [V11.4](volumes.md#v11-4) · [V13.4](volumes.md#v13-4) · [V15.1](volumes.md#v15-1) · [V18.2](volumes.md#v18-2) | [V15.3](volumes.md#v15-3) · [V15.4](volumes.md#v15-4) · [V15.5](volumes.md#v15-5) · [V16.3](volumes.md#v16-3) · [V19.5](volumes.md#v19-5) · [V20.3](volumes.md#v20-3) |
