---
# Author: JunyoungJung · Created: 2026-12-17
id: v09-5
title: RxJava 구독을 어디서 끝낼까요?
summary: 검색 한 번의 응답과 여러 번의 입력을 구분하고, 구독 해제와 화면 갱신의 조건을 따로 살펴봅니다.
applications: [p07-5]
---

검색 버튼을 다섯 번 눌렀습니다. 응답 하나에 책이 두 권씩 온다면 구독 하나에서 열 번 값을 받을까요? 도서 앱의 `get`은 한 번에 **한 페이지 전체**를 돌려줍니다. 한 페이지에 책이 없을 때도 응답은 한 번 옵니다.

## 다섯 번의 입력과 다섯 개의 구독

RxJava의 `Single<Response<Page>>`은 한 요청에서 한 번의 성공이나 오류를 받기에 알맞습니다. P07은 버튼을 누를 때마다 새로 구독합니다. HTTP 503도 이 선언에서는 상태 코드를 가진 `Response`로 도착합니다. 서버에 연결하지 못해 응답 자체가 없다면 `onError`가 불립니다. 취소 버튼을 누르면 구독을 해제하므로 어느 쪽도 기다리지 않고 앱이 직접 취소 안내를 표시합니다.

그렇다면 `Observable`은 언제 쓸까요? 버튼을 누를 때마다 검색어가 하나씩 생기는 **입력 전체**를 구독한다면 한 번 구독한 뒤 값이 여러 번 올 수 있습니다. `Observable`에는 구독자가 몇 건까지 받을지 생산자에게 요청하는 규약이 없습니다. `Flowable`에는 있습니다. 이를 배압이라고 합니다. 소비자가 세 건만 요청했다면 생산자는 세 건까지 보낼 수 있고, 그다음 값을 보내려면 추가 요청이 필요합니다.

사람이 누르는 버튼처럼 생산 속도를 직접 조절할 수 없는 입력도 있습니다. 입력을 쌓아 둘지, 중간 입력을 건너뛸지 먼저 정해야 합니다. 또 B를 받았을 때 이미 출발한 A를 어떻게 할지도 별개로 정합니다. 입력을 한 번에 한 건씩 받았어도 두 통신 작업의 완료 순서는 뒤집힐 수 있습니다.

## 어디에서 기다리고 어디에서 바꿀까요?

`subscribeOn`은 구독을 시작할 스케줄러를 지정합니다. `observeOn`은 그 뒤의 관찰자가 알림을 받을 스케줄러를 바꿉니다. P07의 [Retrofit 어댑터](https://github.com/square/retrofit/blob/2.11.0/retrofit-adapters/rxjava3/src/main/java/retrofit2/adapter/rxjava3/RxJava3CallAdapterFactory.java)는 `create()`로 만들어 통신을 비동기로 시작합니다. 이 예제에서는 `subscribeOn`을 추가하지 않았습니다.

`observeOn(main)` 아래에서 응답을 받는 이유를 생각해 보세요. 취소 버튼도, B의 응답도, 늦은 A의 응답도 같은 메인 스레드에서 현재 번호를 확인하고 화면을 갱신합니다. 순서대로 처리한다는 말은 **서버가 A부터 답한다**는 뜻일까요? B부터 도착했다면 여전히 B, A 순서로 처리합니다. A의 번호와 현재 번호를 대조해야 목록을 지킬 수 있습니다.

## 구독의 수명과 화면의 수명

`Disposable`은 해당 구독을 해제할 수 있는 손잡이입니다. 도서 앱은 진행 중인 구독을 번호별로 보관합니다. B를 취소하면 B만 꺼내 `dispose()`를 부릅니다. A의 응답이 돌아와도 화면 번호는 여전히 B이고, 대기 상태도 끝났으므로 취소 안내가 유지됩니다. 응답을 처리한 구독은 목록에서 빼고, ViewModel을 정리할 때는 남은 구독을 모두 해제합니다.

이 앱에서 쓰는 [Retrofit 구독 해제 코드](https://github.com/square/retrofit/blob/2.11.0/retrofit-adapters/rxjava3/src/main/java/retrofit2/adapter/rxjava3/CallEnqueueObservable.java)는 통신 호출에도 취소를 요청합니다. 그 전에 서버가 이미 요청을 접수했다면 서버 쪽의 작업이나 기록이 남을 수 있습니다. 따라서 서버 로그에서 요청이 사라지는지를 취소의 성공 기준으로 쓰면 곤란합니다.

## Flow로 한 군데씩 옮기기

화면이 [StateFlow를 수집하는 방식](#book/v09-3)을 유지한 채 응답을 받는 쪽만 바꿔 봅시다. 도서 앱은 이미 두 구현 모두 `StateFlow<SearchState>`를 노출합니다. `Single`을 구독하던 곳에서 4단계의 `suspend fun get`을 호출하고 작업을 `viewModelScope`에서 시작합니다. 취소 버튼에는 해당 `Job`을 연결합니다. **호출 뒤에 현재 번호를 다시 읽는 검사**는 그대로 남겨 둡니다.

기존 코드가 여러 값을 내보내는 `Observable`을 제공한다면 [kotlinx-coroutines-rx3의 asFlow](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-rx3/kotlinx.coroutines.rx3/as-flow.html)로 연결할 수도 있습니다. 이 변환은 수집할 때마다 원본을 새로 구독합니다. 구독할 때마다 검색을 시작하는 원본에 수집자를 둘 붙이면 요청도 두 번 나갈 수 있겠죠. 바꾸기 전후에 같은 검색어를 딱 한 번 보내고 서버의 접수 건수부터 세어 보세요.

[RxJava 3의 기본 타입과 스케줄러](https://github.com/ReactiveX/RxJava/tree/v3.1.11) · [P07 5단계로 돌아가기](#book/p07-5)
