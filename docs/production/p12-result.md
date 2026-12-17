<!-- Author: JunyoungJung · Created: 2026-12-17 -->

# P12 AI 채팅 · 실행과 촬영 기록

[촬영 계획](../../production/p12.toml) · [배포 파일과 해시](../../production/p12-release.json) · [서버](../../book/practice/p12/starter/server/README.md) · [단계별 소스](../../book/practice/p12/solution/steps/)

## 문장과 순번을 따로 읽은 결과

2026년 12월 17일, [TutorAtlas V4](https://github.com/Jimmy-Jung/TutorAtlas/tree/f27834fec30735794e4a1cb228841d503ad27a2b/practice/v4-streaming)의 가상 광합성 수업으로 세 번 질문했다. 원본의 MIT 고지와 서버 의존 모듈을 포함했다. 첫 구독의 4번 앞 대기와 1·2·2·4 순서만 실습용으로 바꿀 수 있게 했다. 3번은 ‘교재 42쪽을 ’, 4번은 ‘보면 뿌리는 물’이다. 실제 AI 서비스에 요청하지 않았다.

| 촬영 판본과 debug APK SHA-256 앞 12자리 | 앱에 표시된 턴 | 가상 서버에서 확인한 구독 | 화면과 저장 기록 |
|---|---|---|---|
| 1단계 `c91525a16aa0` | 1797505328154 | after=0 | [첫 문구 3번](../../book/assets/p12-first.jpg) 뒤 13번 완료 |
| 2단계 `03b7a512d917` | 1797505351856 | after=0, after=2 모두 gap=true | [중복 2와 4 도착](../../book/assets/p12-gap.jpg)에도 연속 번호는 2였다. [3과 4를 반영](../../book/assets/p12-replay.jpg)하고 13번에 완료했다. |
| 3단계 `fe6f9a70919b` | 1797505506746 | after=0, after=3 모두 gap=false | 홈 이동 후 [구독 종료 3번과 4번 반영](../../book/assets/p12-resumed.jpg)을 확인했다. 같은 턴에서 13번에 완료했다. |

각 턴에 질문 접수 1회와 `complete?seq=13`의 HTTP 200이 남았다. SQLite에 기록된 세 턴의 `delivery.state`는 completed, `delivery.seq`는 13이었다. 세 건 모두 `answer`와 `delivery.text`가 같았다. 2단계의 별도 진단에서 홈으로 이동해도 재구독이 없었다. 3단계 첫 촬영 역시 짧게 홈에 머문 뒤 구독이 한 번뿐이어서 제외했다. 다시 촬영할 때는 3번 뒤 홈에 약 5초 머물고 돌아왔다. 이때 두 번째 GET과 앱에 표시한 턴·순번이 일치했다.

## 독립적으로 확인한 검사와 한계

- Python 3.12.13, FastAPI 0.128.0과 Uvicorn 0.40.0을 사용했다. 서버 테스트는 원본의 정상 순서를 먼저 검출했고, 실험 모드를 추가한 뒤 1·2·2·4와 3~13 및 완료 본문이 일치했다. Android는 호스트 127.0.0.1의 18042 포트에 10.0.2.2로 접근했다.
- JBR 21.0.10, Gradle 9.5.0, AGP 9.3.3, Kotlin Compose 플러그인 2.2.10, compile SDK 36.1, target 36, min 24, OkHttp 4.12.0을 썼다. 시작 앱과 각 단계의 debug APK를 빌드했다. JVM의 진행 2건과 문구 1건에 대한 검사를 통과했다. 중복과 누락 검사에서 기대한 2 대신 4가 나온 뒤 판정 코드를 수정해 두 테스트가 모두 통과했다.
- 에뮬레이터 AtlasPhone API 36.1, 1080×2400에서 각 단계의 `org.androidatlas.chat`을 설치·실행했다. 앱과 서버 동작은 에이전트가 확인했다. 첫 문구 사진은 1단계 화면 녹화에서 추출했고 다른 사진은 기기의 화면 캡처다. 사진의 위쪽 1080×1860을 사용했다. 단계별 무음 영상은 기기 화면을 630×1400으로 축소하고 마지막 화면을 약 2초 연장했다. 한국어 자막과 함께 각 장면의 문구를 대조했다.
- 3단계 시점의 출판 함수가 만든 시작 ZIP 59개 파일과 완성 ZIP 68개 파일을 각 소스와 바이트 단위로 대조했다. 시작 ZIP을 풀고 출판 HTML에서 단계별 Kotlin 코드 블록을 차례로 적용해 각 인용 판본과 최종 앱의 Kotlin 파일이 일치했다. 재구성한 프로젝트에서 서버 테스트와 JVM 검사, debug APK 조립까지 통과했다.
- 이 기록은 명령행 빌드와 가상 기기, 로컬 HTTP 서버의 결과다. Studio 조작, 실물 휴대전화, 프로세스 종료 후 복원, 무선망 장애와 Swift 앱 실행은 이 세 단계에서 확인하지 않았다.
