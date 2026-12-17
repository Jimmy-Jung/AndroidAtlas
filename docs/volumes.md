<!-- Author: JunyoungJung · Created: 2026-12-17 -->

# 지식 교재 20권 상세 목차

[첫 학습 경로](paths.md) · [프로젝트](projects.md) · [iOS 비교 사전](ios.md) · [설계 안내](../README.md)

각 권의 첫 질문에서 출발해 다섯 장을 차례로 읽는다. **통독 전**에는 해당 권을 깊게 읽을 때 도움이 되는 장을 표시했다. 실습 중 특정 장만 열었다면 해당 행의 실습 링크를 눌러 원래 단계로 돌아가면 된다. 단계 번호 없이 프로젝트만 표시된 링크는 시작 전 읽을 내용이나 추가로 탐구할 주제다. 예를 들어 P02를 만들다가 V08.2에서 회전과 재구성의 차이를 읽고 다시 P02의 입력 복원 단계로 돌아간다.

| 권 | 분야 | 먼저 떠올릴 질문 |
|---|---|---|
| V01 | [Android 개관](#v01) | 실행 버튼에서 첫 화면까지 어느 과정을 거칠까? |
| V02 | [Android Studio](#v02) | 어느 화면에서 무엇을 확인할까? |
| V03 | [Kotlin](#v03) | Swift에서 가져온 가정 중 무엇을 바꿔야 할까? |
| V04 | [Java와 JVM](#v04) | Java 앱을 읽고 Kotlin과 섞어 쓰려면? |
| V05 | [Android 내부 구조](#v05) | 앱 아이콘을 누른 뒤 누가 프로세스를 시작할까? |
| V06 | [Android 프레임워크](#v06) | 화면과 앱은 각각 언제 만들어지고 사라질까? |
| V07 | [View와 XML](#v07) | 기존 앱에서 입력 이벤트를 어떻게 따라갈까? |
| V08 | [Jetpack Compose](#v08) | 화면이 바뀔 때 무엇을 다시 실행할까? |
| V09 | [동시성과 반응형 처리](#v09) | 화면을 떠난 뒤에도 결과가 도착한다면? |
| V10 | [네트워크](#v10) | 응답이 늦거나 중간에 끊길 때 무엇을 보여 줄까? |
| V11 | [저장과 데이터](#v11) | 앱을 닫아도 남겨야 하는 값은 무엇일까? |
| V12 | [그래픽과 렌더링](#v12) | 손가락으로 그린 선은 어떻게 픽셀이 될까? |
| V13 | [미디어](#v13) | 재생 화면과 실제 재생 작업은 얼마나 오래 살아야 할까? |
| V14 | [시스템 연동](#v14) | 앱 바깥의 동작을 어떻게 사용자에게 돌려줄까? |
| V15 | [앱 설계](#v15) | 기능이 늘어날수록 어떤 책임을 분리할까? |
| V16 | [빌드 시스템](#v16) | 동기화와 빌드와 설치는 어디서 갈라질까? |
| V17 | [네이티브 개발](#v17) | Kotlin과 네이티브 코드 사이에서 누가 메모리를 소유할까? |
| V18 | [테스트](#v18) | 어떤 실수는 기기에서만 보일까? |
| V19 | [성능과 장애 분석](#v19) | 멈춤과 느린 반응을 어떻게 구별할까? |
| V20 | [보안과 배포](#v20) | 누가 어떤 앱과 데이터에 접근할 수 있을까? |

<a id="v01"></a>

## V01 Android 개관

**실행 버튼에서 첫 화면까지 어느 과정을 거칠까?**

통독 전 · 바로 시작

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v01-1"></a>V01.1 | Android OS·SDK·Jetpack의 역할 | [P00](projects.md#p00) |
| <a id="v01-2"></a>V01.2 | 프로젝트·모듈·소스와 리소스 | [P00](projects.md#p00) · [P01 2단계](projects.md#p01-2) |
| <a id="v01-3"></a>V01.3 | Manifest와 실행 진입점 | [P00](projects.md#p00) |
| <a id="v01-4"></a>V01.4 | APK 설치와 AAB 배포·서명 | [P13](projects.md#p13) |
| <a id="v01-5"></a>V01.5 | 기기 API와 min·compile·target SDK | [P00](projects.md#p00) |

**학습 확인** · 첫 문구를 바꿔 소스부터 설치한 앱까지 경로를 그린다.

<a id="v02"></a>

## V02 Android Studio

**어느 화면에서 무엇을 확인할까?**

통독 전 · [V01.1](volumes.md#v01-1)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v02-1"></a>V02.1 | macOS 설치·SDK Manager·JDK와 기기 이미지 | [P00 1단계](projects.md#p00-1) |
| <a id="v02-2"></a>V02.2 | Empty Activity·프로젝트 창·Gradle 동기화 | [P00 2단계](projects.md#p00-2) |
| <a id="v02-3"></a>V02.3 | Device Manager·AVD·실기기·Run과 Preview | [P00 2단계](projects.md#p00-2) · [P01](projects.md#p01) |
| <a id="v02-4"></a>V02.4 | 중단점·변수·Logcat·스택 읽기 | [P00 5단계](projects.md#p00-5) |
| <a id="v02-5"></a>V02.5 | 이름 변경·Find Usages·Layout Inspector·Profiler | [P00](projects.md#p00) · [P01](projects.md#p01) |

**학습 확인** · 실행 기기를 바꾸고 같은 함수에서 멈춰 매개변수를 읽는다.

<a id="v03"></a>

## V03 Kotlin

**Swift에서 가져온 가정 중 무엇을 바꿔야 할까?**

통독 전 · [V01.1](volumes.md#v01-1)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v03-1"></a>V03.1 | val·var·함수·문자열·기본 인자 | [P00 3단계](projects.md#p00-3) · [P01](projects.md#p01) · [P02](projects.md#p02) · [P03 3단계](projects.md#p03-3) |
| <a id="v03-2"></a>V03.2 | 널 허용·스마트 캐스트·when과 변환 | [P02 2단계](projects.md#p02-2) · [P03 1단계](projects.md#p03-1) |
| <a id="v03-3"></a>V03.3 | 람다·확장·범위 함수·컬렉션 변환 | [P02 1단계](projects.md#p02-1) · [P04](projects.md#p04) · [P06 1단계](projects.md#p06-1) |
| <a id="v03-4"></a>V03.4 | 인터페이스·object·data class·sealed 계층과 복사 | [P04 1단계](projects.md#p04-1) · [P05 1단계](projects.md#p05-1) · [P07](projects.md#p07) |
| <a id="v03-5"></a>V03.5 | 제네릭·변성·인라인·reified와 위임 | [P03](projects.md#p03) |

**학습 확인** · 변환 실패와 0을 구별하고 복제한 태그 목록의 공유 여부를 설명한다.

<a id="v04"></a>

## V04 Java와 JVM

**Java 앱을 읽고 Kotlin과 섞어 쓰려면?**

통독 전 · [V03.1](volumes.md#v03-1)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v04-1"></a>V04.1 | 클래스·생성자·static·접근 제어 | [P02](projects.md#p02) |
| <a id="v04-2"></a>V04.2 | 인터페이스·상속·익명 클래스와 리스너 | [P02 4단계](projects.md#p02-4) |
| <a id="v04-3"></a>V04.3 | 컬렉션·제네릭·와일드카드와 타입 소거 | [P02](projects.md#p02) |
| <a id="v04-4"></a>V04.4 | 예외·자원 해제·동등성과 해시 | [P02](projects.md#p02) |
| <a id="v04-5"></a>V04.5 | Kotlin 상호 호출·플랫폼 타입·SAM·바이트코드 | [P02](projects.md#p02) |

**학습 확인** · Java 리스너를 Kotlin으로 옮기고 null이 들어오는 경계를 테스트한다.

<a id="v05"></a>

## V05 Android 내부 구조

**앱 아이콘을 누른 뒤 누가 프로세스를 시작할까?**

통독 전 · [V01.3](volumes.md#v01-3) · [V06.2](volumes.md#v06-2)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v05-1"></a>V05.1 | Linux 프로세스·UID·샌드박스 | [P13](projects.md#p13) |
| <a id="v05-2"></a>V05.2 | Zygote·system_server와 앱 시작 | [P00](projects.md#p00) |
| <a id="v05-3"></a>V05.3 | DEX·ART·JIT와 AOT·GC | [P05](projects.md#p05) |
| <a id="v05-4"></a>V05.4 | Binder·Parcel·시스템 서비스 호출 | [P10](projects.md#p10) |
| <a id="v05-5"></a>V05.5 | 프로세스 우선순위와 시스템 종료·재시작 | [P05](projects.md#p05) · [P12](projects.md#p12) |

**학습 확인** · 시작 로그와 프로세스 ID로 Activity 재생성과 프로세스 교체를 구분한다.

<a id="v06"></a>

## V06 Android 프레임워크

**화면과 앱은 각각 언제 만들어지고 사라질까?**

통독 전 · [V01.3](volumes.md#v01-3) · [V03.1](volumes.md#v03-1)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v06-1"></a>V06.1 | Application·Activity·Context와 리소스 | [P00](projects.md#p00) · [P01 2단계](projects.md#p01-2) |
| <a id="v06-2"></a>V06.2 | 생명주기 콜백·구성 변경·저장 상태 | [P02 3단계](projects.md#p02-3) · [P04 3단계](projects.md#p04-3) · [P05](projects.md#p05) · [P09 4단계](projects.md#p09-4) · [P10](projects.md#p10) · [P11 3단계](projects.md#p11-3) · [P12](projects.md#p12) |
| <a id="v06-3"></a>V06.3 | Intent·결과 전달·Manifest와 외부 진입 | [P09 1단계](projects.md#p09-1) |
| <a id="v06-4"></a>V06.4 | 태스크·백 스택·뒤로 가기·딥 링크 | [P05 3단계](projects.md#p05-3) |
| <a id="v06-5"></a>V06.5 | 창 크기·다중 창·인셋·리소스 대체 | [P01 3단계](projects.md#p01-3) · [P11](projects.md#p11) |

**학습 확인** · 회전·홈·뒤로 가기에서 콜백과 복원된 값을 따로 적는다.

<a id="v07"></a>

## V07 View와 XML

**기존 앱에서 입력 이벤트를 어떻게 따라갈까?**

통독 전 · [V06.1](volumes.md#v06-1) · [V03.3](volumes.md#v03-3)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v07-1"></a>V07.1 | XML·인플레이션·View Binding과 클릭 | [P02 4단계](projects.md#p02-4) · [P04](projects.md#p04) |
| <a id="v07-2"></a>V07.2 | 측정·배치·그리기·커스텀 View | [P09 3단계](projects.md#p09-3) |
| <a id="v07-3"></a>V07.3 | Fragment와 뷰 수명·전환·복원 | [P04](projects.md#p04) |
| <a id="v07-4"></a>V07.4 | RecyclerView·재활용·목록 차이 계산 | [P04 5단계](projects.md#p04-5) |
| <a id="v07-5"></a>V07.5 | ComposeView와 AndroidView의 생성·갱신·해제 | [P01](projects.md#p01) · [P09](projects.md#p09) |

**학습 확인** · 목록을 왕복해 중복 리스너를 찾고 한 행을 Compose로 교체한다.

<a id="v08"></a>

## V08 Jetpack Compose

**화면이 바뀔 때 무엇을 다시 실행할까?**

통독 전 · [V03.1](volumes.md#v03-1)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v08-1"></a>V08.1 | Composable·Material·Modifier·배치와 미리 보기 | [P00 4단계](projects.md#p00-4) · [P01 1단계](projects.md#p01-1) · [P02](projects.md#p02) · [P03](projects.md#p03) |
| <a id="v08-2"></a>V08.2 | 상태 읽기·재구성·remember와 rememberSaveable | [P02 3단계](projects.md#p02-3) |
| <a id="v08-3"></a>V08.3 | 값과 이벤트·상태 끌어올리기·입력 검증 | [P02 1단계](projects.md#p02-1) · [P03 2단계](projects.md#p03-2) · [P04 2단계](projects.md#p04-2) · [P05 2단계](projects.md#p05-2) · [P09](projects.md#p09) |
| <a id="v08-4"></a>V08.4 | 목록 키·화면 이동·적응형 UI와 접근성 | [P01 4단계](projects.md#p01-4) · [P04 3단계](projects.md#p04-3) · [P07](projects.md#p07) · [P13](projects.md#p13) |
| <a id="v08-5"></a>V08.5 | 효과의 키·취소·스냅샷·재구성과 건너뛰기 | [P12 3단계](projects.md#p12-3) |

**학습 확인** · 정답 펼침과 입력문을 어느 수준에서 소유하고 복원할지 정한다.

<a id="v09"></a>

## V09 동시성과 반응형 처리

**화면을 떠난 뒤에도 결과가 도착한다면?**

통독 전 · [V03.3](volumes.md#v03-3) · [V06.2](volumes.md#v06-2)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v09-1"></a>V09.1 | 스레드·Handler·Looper·메인 큐 | [P07](projects.md#p07) |
| <a id="v09-2"></a>V09.2 | suspend·Dispatcher·구조적 동시성·취소 | [P04 4단계](projects.md#p04-4) · [P07](projects.md#p07) · [P08](projects.md#p08) · [P10](projects.md#p10) · [P12](projects.md#p12) |
| <a id="v09-3"></a>V09.3 | Flow·StateFlow·SharedFlow와 수명에 맞춘 수집 | [P04 4단계](projects.md#p04-4) · [P05 3단계](projects.md#p05-3) · [P07 2단계](projects.md#p07-2) · [P12](projects.md#p12) |
| <a id="v09-4"></a>V09.4 | 예외 전파·감독·시간 제한과 자원 반환 | [P07](projects.md#p07) · [P12 4단계](projects.md#p12-4) |
| <a id="v09-5"></a>V09.5 | RxJava Observable·Flowable·스케줄러·구독 해제와 Flow 이행 | [P07 5단계](projects.md#p07-5) |

**학습 확인** · 순서가 뒤집힌 두 요청을 코루틴과 RxJava로 처리하고 취소 시점을 비교한다.

<a id="v10"></a>

## V10 네트워크

**응답이 늦거나 중간에 끊길 때 무엇을 보여 줄까?**

통독 전 · [V09.2](volumes.md#v09-2) · [V03.4](volumes.md#v03-4)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v10-1"></a>V10.1 | HTTP·상태 코드·JSON과 모델 변환 | [P07 1단계](projects.md#p07-1) · [P08 1단계](projects.md#p08-1) · [P12](projects.md#p12) |
| <a id="v10-2"></a>V10.2 | OkHttp·Retrofit·요청 구성과 응답 매핑 | [P07 1단계](projects.md#p07-1) |
| <a id="v10-3"></a>V10.3 | 취소·타임아웃·재시도와 중복 방지 | [P07 3단계](projects.md#p07-3) |
| <a id="v10-4"></a>V10.4 | 캐시·검증 요청·오프라인 읽기 | [P08 3단계](projects.md#p08-3) |
| <a id="v10-5"></a>V10.5 | SSE와 WebSocket·프레이밍·재접속과 순번 | [P12 1단계](projects.md#p12-1) · [P13 4단계](projects.md#p13-4) |

**학습 확인** · 검색 응답의 역전과 스트림의 중복을 서로 다른 테스트로 재현한다.

<a id="v11"></a>

## V11 저장과 데이터

**앱을 닫아도 남겨야 하는 값은 무엇일까?**

통독 전 · [V03.2](volumes.md#v03-2) · [V06.1](volumes.md#v06-1)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v11-1"></a>V11.1 | 파일·캐시·URI·공유 저장소 | [P09 2단계](projects.md#p09-2) |
| <a id="v11-2"></a>V11.2 | DataStore 설정·기본값·갱신 | [P05 4단계](projects.md#p05-4) · [P11 4단계](projects.md#p11-4) |
| <a id="v11-3"></a>V11.3 | SQLite·키·관계·인덱스와 쿼리 | [P05 3단계](projects.md#p05-3) · [P06 2단계](projects.md#p06-2) |
| <a id="v11-4"></a>V11.4 | Room 엔티티·DAO·Flow·트랜잭션 | [P04 4단계](projects.md#p04-4) · [P05 3단계](projects.md#p05-3) · [P06 4단계](projects.md#p06-4) · [P08](projects.md#p08) · [P13 3단계](projects.md#p13-3) |
| <a id="v11-5"></a>V11.5 | 스키마 이전·충돌·오프라인 동기화 | [P05 4단계](projects.md#p05-4) · [P06](projects.md#p06) · [P08 3단계](projects.md#p08-3) |

**학습 확인** · 기존 메모를 남긴 채 필드를 추가하고 이전 데이터로 조회한다.

<a id="v12"></a>

## V12 그래픽과 렌더링

**손가락으로 그린 선은 어떻게 픽셀이 될까?**

통독 전 · [V06.5](volumes.md#v06-5) · [V08.1](volumes.md#v08-1)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v12-1"></a>V12.1 | 좌표·밀도·터치와 변환 | [P09 3단계](projects.md#p09-3) |
| <a id="v12-2"></a>V12.2 | Path·Canvas·클리핑·비트맵 | [P09 3단계](projects.md#p09-3) |
| <a id="v12-3"></a>V12.3 | 측정부터 프레임 제출까지·Choreographer | [P09](projects.md#p09) |
| <a id="v12-4"></a>V12.4 | RenderThread·GPU·버퍼와 화면 합성 | [P11](projects.md#p11) |
| <a id="v12-5"></a>V12.5 | SurfaceView·TextureView·영상 위 오버레이 | [P11 1단계](projects.md#p11-1) |

**학습 확인** · 저장한 좌표를 다른 크기의 화면에 그리고 영상 위 표식 위치를 대조한다.

<a id="v13"></a>

## V13 미디어

**재생 화면과 실제 재생 작업은 얼마나 오래 살아야 할까?**

통독 전 · [V06.2](volumes.md#v06-2) · [V09.2](volumes.md#v09-2)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v13-1"></a>V13.1 | 컨테이너·코덱·트랙과 재생 시간 | [P10 1단계](projects.md#p10-1) · [P11](projects.md#p11) |
| <a id="v13-2"></a>V13.2 | Media3·ExoPlayer·준비·오류·해제 | [P10 1단계](projects.md#p10-1) · [P11](projects.md#p11) |
| <a id="v13-3"></a>V13.3 | MediaSession·서비스·오디오 포커스와 제어 | [P10 2단계](projects.md#p10-2) · [P10 4단계](projects.md#p10-4) |
| <a id="v13-4"></a>V13.4 | 탐색·버퍼링·자막·재생 위치와 PiP | [P11 2단계](projects.md#p11-2) · [P13 2단계](projects.md#p13-2) |
| <a id="v13-5"></a>V13.5 | MediaCodec 입력·출력 버퍼·Surface와 디코딩 | [P11 5단계](projects.md#p11-5) |

**학습 확인** · 백그라운드 재생과 화면 복귀 시 플레이어 수를 비교한다.

<a id="v14"></a>

## V14 시스템 연동

**앱 바깥의 동작을 어떻게 사용자에게 돌려줄까?**

통독 전 · [V06.3](volumes.md#v06-3)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v14-1"></a>V14.1 | 권한 요청·거부·대체 경로와 사진 선택 | [P08 2단계](projects.md#p08-2) · [P09 1단계](projects.md#p09-1) |
| <a id="v14-2"></a>V14.2 | 알림 채널·알림 탭·PendingIntent | [P08](projects.md#p08) · [P10 3단계](projects.md#p10-3) |
| <a id="v14-3"></a>V14.3 | 서비스·포그라운드 서비스와 실행 조건 | [P08](projects.md#p08) · [P10 2단계](projects.md#p10-2) |
| <a id="v14-4"></a>V14.4 | WorkManager·제약·고유 작업과 재시도 | [P08 4단계](projects.md#p08-4) |
| <a id="v14-5"></a>V14.5 | 브로드캐스트·콘텐츠 제공자·앱 간 공유 | [P09](projects.md#p09) · [P10](projects.md#p10) |

**학습 확인** · 선택 취소와 접근 실패를 구별하고 같은 작업이 중복 예약되는지 검사한다.

<a id="v15"></a>

## V15 앱 설계

**기능이 늘어날수록 어떤 책임을 분리할까?**

통독 전 · [V08.3](volumes.md#v08-3) · [V09.3](volumes.md#v09-3)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v15-1"></a>V15.1 | 화면 상태·이벤트·ViewModel과 저장 상태 | [P04 3단계](projects.md#p04-3) · [P13](projects.md#p13) |
| <a id="v15-2"></a>V15.2 | 저장소·데이터 원천·변환 위치 | [P04](projects.md#p04) · [P06 3단계](projects.md#p06-3) · [P07](projects.md#p07) |
| <a id="v15-3"></a>V15.3 | 유스케이스 도입 판단·Clean Architecture와 의존 방향 | [P06](projects.md#p06) · [P13 1단계](projects.md#p13-1) |
| <a id="v15-4"></a>V15.4 | 생성 위치·수동 의존성 주입·Hilt와 수명 | [P08](projects.md#p08) · [P13 5단계](projects.md#p13-5) |
| <a id="v15-5"></a>V15.5 | 기능별 모듈·공개 계약·교체 비용 | [P13 5단계](projects.md#p13-5) |

**학습 확인** · 강의 목록의 로컬 구현을 가짜 구현으로 바꾸고 영향을 받는 코드를 기록한다.

<a id="v16"></a>

## V16 빌드 시스템

**동기화와 빌드와 설치는 어디서 갈라질까?**

통독 전 · [V01.2](volumes.md#v01-2) · [V02.2](volumes.md#v02-2)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v16-1"></a>V16.1 | Wrapper·Gradle JDK·settings와 프로젝트 | [P00](projects.md#p00) |
| <a id="v16-2"></a>V16.2 | AGP·플러그인·Kotlin DSL·의존성 해석 | [P00](projects.md#p00) |
| <a id="v16-3"></a>V16.3 | 소스 세트·리소스 병합·빌드 유형과 제품 버전 | [P13 6단계](projects.md#p13-6) |
| <a id="v16-4"></a>V16.4 | 작업 그래프·증분 빌드·캐시와 빌드 분석 | [P13](projects.md#p13) |
| <a id="v16-5"></a>V16.5 | DEX·R8·리소스 축소·패키징과 매핑 | [P13](projects.md#p13) |

**학습 확인** · 두 변형의 앱 ID와 리소스를 비교하고 의존성 충돌의 근거를 찾는다.

<a id="v17"></a>

## V17 네이티브 개발

**Kotlin과 네이티브 코드 사이에서 누가 메모리를 소유할까?**

통독 전 · [V04.5](volumes.md#v04-5) · [V16.2](volumes.md#v16-2)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v17-1"></a>V17.1 | NDK·ABI·CMake와 공유 라이브러리 | [P02](projects.md#p02) · [P09](projects.md#p09) |
| <a id="v17-2"></a>V17.2 | C++ 함수·C ABI·JNI 호출과 등록 | [P02](projects.md#p02) · [P09](projects.md#p09) |
| <a id="v17-3"></a>V17.3 | 문자열·배열·로컬 및 전역 참조·스레드 | [P09](projects.md#p09) |
| <a id="v17-4"></a>V17.4 | Rust 라이브러리·FFI·오류 전달과 해제 | [P09](projects.md#p09) |
| <a id="v17-5"></a>V17.5 | LLDB·네이티브 크래시·심볼과 호출 비용 | [P09](projects.md#p09) |

**학습 확인** · 같은 입력을 Kotlin·C++·Rust로 처리해 결과와 오류를 대조한다.

<a id="v18"></a>

## V18 테스트

**어떤 실수는 기기에서만 보일까?**

통독 전 · [V03.1](volumes.md#v03-1) · [V02.3](volumes.md#v02-3)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v18-1"></a>V18.1 | 순수 함수·경계값과 로컬 단위 검사 | [P02 2단계](projects.md#p02-2) · [P03 4단계](projects.md#p03-4) |
| <a id="v18-2"></a>V18.2 | 가짜 저장소·코루틴 가상 시간·흐름 검사 | [P06 4단계](projects.md#p06-4) · [P07 4단계](projects.md#p07-4) · [P12 2단계](projects.md#p12-2) · [P12 5단계](projects.md#p12-5) · [P13](projects.md#p13) |
| <a id="v18-3"></a>V18.3 | Compose 의미 정보·View 매처·계측 UI 검사 | [P02](projects.md#p02) · [P03](projects.md#p03) |
| <a id="v18-4"></a>V18.4 | 화면 재생성·프로세스 복원과 통합 시나리오 | [P04](projects.md#p04) · [P05](projects.md#p05) · [P12](projects.md#p12) |
| <a id="v18-5"></a>V18.5 | 기기 조합·불안정 테스트·회귀 판정과 CI | [P13 5단계](projects.md#p13-5) |

**학습 확인** · 한 오류의 재현 범위를 함수·앱·실기기 검사로 나누어 보고한다.

<a id="v19"></a>

## V19 성능과 장애 분석

**멈춤과 느린 반응을 어떻게 구별할까?**

통독 전 · [V02.4](volumes.md#v02-4) · [V05.3](volumes.md#v05-3)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v19-1"></a>V19.1 | 측정 조건·빌드 유형·기준선과 Profiler | [P06](projects.md#p06) |
| <a id="v19-2"></a>V19.2 | 힙·참조 경로·GC·누수 분석 | [P10](projects.md#p10) |
| <a id="v19-3"></a>V19.3 | 메인 스레드·ANR·스택과 시스템 추적 | [P13](projects.md#p13) |
| <a id="v19-4"></a>V19.4 | 프레임 지연·재구성·Perfetto | [P11](projects.md#p11) |
| <a id="v19-5"></a>V19.5 | Macrobenchmark·시작·스크롤·Baseline Profile | [P13 6단계](projects.md#p13-6) |

**학습 확인** · 같은 기기와 데이터로 변경 전후를 측정하고 변동 폭을 남긴다.

<a id="v20"></a>

## V20 보안과 배포

**누가 어떤 앱과 데이터에 접근할 수 있을까?**

통독 전 · [V01.4](volumes.md#v01-4) · [V16.3](volumes.md#v16-3)

| 장 | 배울 내용 | 적용할 실습 |
|---|---|---|
| <a id="v20-1"></a>V20.1 | 앱 격리·외부 노출 구성요소·입력 검증 | [P13](projects.md#p13) |
| <a id="v20-2"></a>V20.2 | 민감 정보·로그·네트워크 보안·Keystore | [P13](projects.md#p13) |
| <a id="v20-3"></a>V20.3 | 서명 키·업로드 키·AAB·버전 관리 | [P13 6단계](projects.md#p13-6) |
| <a id="v20-4"></a>V20.4 | Play 내부 테스트·권한 고지와 데이터 보안 | [P13](projects.md#p13) |
| <a id="v20-5"></a>V20.5 | CI·배포 단계·오류 관찰·수정 버전 | [P13](projects.md#p13) |

**학습 확인** · 가상 사용자 자료로 배포 후보를 검토하고 서명과 실제 게시 절차를 구분한다.
