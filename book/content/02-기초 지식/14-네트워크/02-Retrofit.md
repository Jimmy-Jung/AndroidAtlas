---
# Author: JunyoungJung · Created: 2026-12-17
id: v10-2
title: Retrofit과 OkHttp로 검색 요청 만들기
summary: 한글과 기호를 가진 검색어가 하나의 질의 값으로 전달되고 응답이 화면 상태로 바뀌는 순서를 따라갑니다.
applications: [p07-1]
---

‘한글 & 책’을 검색한다고 해 봅시다. 문자열을 그대로 이어 붙이면 서버는 `&` 뒤를 다음 매개변수로 해석할 수 있습니다. 입력한 글자와 주소를 구성하는 기호를 어떻게 나눌까요?

## 인자를 하나씩 넘기는 이유

:::code
file: practice/p07/solution/checkpoints/p07-2/Catalog.kt
start: 'interface Catalog'
end: '.create(Catalog::class.java)'
:::

`@GET("books")`의 경로가 끝에 슬래시가 있는 기본 주소에 붙습니다. `@Query("q")`에는 검색창의 원문을 전달합니다. Retrofit과 OkHttp가 URL을 구성하면서 값 안의 `&`를 `%26`으로 인코딩합니다. 요청 번호는 `@Query("id")`라는 별도 인자입니다. 직접 먼저 인코딩하면 퍼센트 기호도 다시 인코딩될 수 있습니다.

`Retrofit.Builder`에 등록한 OkHttp 클라이언트가 연결과 HTTP 송수신을 맡습니다. 예제에서는 끊긴 연결을 관찰하려고 `retryOnConnectionFailure(false)`를 설정했습니다. 서버 창에서 같은 검색어를 두 번 봤다고 해서 자동 재시도라고 단정할 수 있을까요? 먼저 화면의 요청 번호도 두 번 바뀌었는지 봅니다.

## 어떤 실패가 함수 밖으로 나오나요?

`get`의 반환형은 `Response<Page>`입니다. 200에 유효한 JSON이 오면 Gson 변환기가 읽은 객체를 `body()`로 얻습니다. 503이면 `isSuccessful`이 거짓이고 `code()`에서 503을 읽을 수 있습니다. 오류 본문은 `errorBody()` 쪽입니다. 응답이 오기 전에 연결이 끊기거나 본문을 읽지 못하면 호출 자체에서 예외가 날 수 있습니다.

Swift에서 `URLSession`으로 받은 응답과 데이터를 검사한 후 `JSONDecoder`를 호출하던 순서를 떠올려 보세요. 여기서는 성공 본문을 객체로 변환하는 작업이 `api.get` 안에서 일어납니다. 잘못된 JSON을 보냈을 때 `response.body()` 줄에 건 중단점에 도달하지 않는 이유입니다. `get`의 예외 처리와 응답을 검사하는 분기를 따로 따라가 보세요.

[Retrofit 문서](https://lysine.dev/retrofit/) · [JSON 구조 확인하기](#book/v10-1) · [P07 1단계로 돌아가기](#book/p07-1)
