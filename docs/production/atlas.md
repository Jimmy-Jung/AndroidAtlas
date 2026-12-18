<!-- Author: 정준영 · Created: 2026-12-17 · Updated: 2026-12-18 -->

# Atlas에 실습과 영상을 연결하는 방법

[제작 시스템](README.md) · [촬영과 검수](evidence.md) · [P00 계획](../../production/p00.toml)

## 채택한 구조

AndroidAtlas는 **Atlas의 기본 Markdown 리더와 AndroidAtlas 전용 출판 함수**를 함께 쓴다. 여기서 출판 함수는 원고를 정적 파일로 변환한다. 외부 서버로 전송하는 일은 포함하지 않는다.

- 공통 리더가 목차, 검색, 지식맵, 읽기 기록, 메모, 이미지, 퀴즈, 코드 인용을 담당한다. AndroidAtlas는 프로젝트 순서, 구현별 자료, 영상과 자막, 다운로드할 소스, 단계별 복귀 위치를 관리한다.
- [TutorAtlas의 출판 함수](https://github.com/Jimmy-Jung/TutorAtlas/blob/f27834fec30735794e4a1cb228841d503ad27a2b/tutor_atlas/book.py)는 자체 원고·실험과 함께 `assemble_site`를 호출한다. 새 교재에는 그 전용 화면을 유지할 이유가 적다. 기본 리더를 쓰면 공통 읽기 기능을 또 구현하지 않아도 된다. 반면 확장 지점이 바뀌면 호환성 검사를 다시 해야 한다.
- Markdown만 쓰는 방법은 가장 단순하지만 실제 패키지에서 로컬 MP4 링크는 거부됐다. 영상만을 위해 Atlas 자체를 수정하면 다른 교재까지 영향이 간다. 처음에는 제공된 확장 지점에서 처리한다.

### 확인한 패키지

[프로젝트 설정](../../pyproject.toml)과 [잠금 파일](../../uv.lock)은 Atlas 0.5.1을 사용한다. [실행 스크립트](../../Start.command)는 저장소에 포함된 wheel의 SHA-256을 확인한다. 패키지를 교체할 때는 세 파일을 함께 갱신한다. 인접 Atlas 작업 폴더에 의존하지 않는다.

## 파일 배치와 변환 순서

다음은 파일럿의 배치다. [출판 함수](../../android_atlas/publisher.py)는 각 프로젝트의 `pNN-release.json`과 대응하는 `pNN.toml`을 대조한다. 단계 번호, 프로젝트 이름과 ZIP 주소는 프로젝트마다 따로 지정한다. 이전 P00의 `downloads/starter.zip` 등은 보존하고 P01부터 `downloads/p01/starter.zip`처럼 구분한다. [P00 검증 기록](p00-result.md)과 [P01 검증 기록](p01-result.md), [P02 검증 기록](p02-result.md)에 실제 확인 범위를 적었다.

```text
AndroidAtlas/
  docs/                          설계·학습 범위·검토 기록
  production/p00.toml             장면 계획과 지식 교재 연결
  skills/android-atlas-author/    집필 규칙과 계획 검사기
  pyproject.toml                  출판 함수 등록과 의존성 고정
  android_atlas/publisher.py      출판 입력 검사와 파일 결합
  web/reader-extension.js         절별 자료·영상·코드 복사
  web/reader-extension.css        실습 영역의 반응형 배치
  book/atlas.yaml                 교재 ID와 기능 설정
  book/content/                   실습과 지식 원고
  book/practice/                  단계별 검증 소스
  book/assets/                    본문에서 쓰는 공개용 이미지
  media/                          선별한 영상·자막
```

1. **시작점**은 프로젝트 루트다. `pyproject.toml`의 `[project.entry-points."atlas.publishers"]`에 `android-atlas = "android_atlas.publisher:build_site"`를 등록한다. `[tool.atlas]`에서 같은 publisher와 `book`, `production`, `media`, `web`, `android_atlas` 감시 폴더를 지정한다. 루트에 `atlas.yaml`이 있으면 Atlas가 기본 생성기를 먼저 호출하므로 교재 설정은 `book/` 아래 둔다.
2. **원고 변환**은 `compile_book(root / "book")`이 맡는다. `book/atlas.yaml`에는 `id: android-atlas`, 교재 제목, `preset: textbook`, `sources: [practice]`를 둔다. 이 sources가 코드 인용을 허용하는 범위다. 앞의 감시 폴더 목록과 역할이 다르다.
3. **자료 결합**은 AndroidAtlas가 맡는다. 촬영 계획의 장면 키를 검증 기록과 대조해 승인된 공개 항목만 추린다. 절 ID별 자료 목록을 데이터로 직렬화한다. 파일 이름과 URL에는 상대 경로를 사용하고 상위 경로·심볼릭 링크·중복 이름·원본 로그는 거부한다.
4. **화면 변환**은 `reader_files(book, extensions=...)`로 처리한다. 확장 JS와 CSS는 텍스트로 전달한다. 반환된 정적 파일에 원고 이미지, 허용한 영상과 자막, 검증 소스 묶음을 이름 충돌 검사 후 추가한다. 최종 반환은 상대 파일 이름과 바이트의 사전이다. 충돌 시 덮어쓰지 않고 양쪽 출처를 보고한다.
5. **결과 확인**은 루트 기준 `atlas check .`와 `atlas build . -o "$agent_build_dir/site"`로 진행한다. 출판 함수 설치와 외장 경로 준비가 선행돼야 한다. `atlas check book`은 원고만 따로 점검할 때 쓴다. 기본 생성기만 통과한 상태로 영상 연결 성공을 판정하지 않는다.

## 번호 없는 두 글을 이어 읽기

[교재 설정](../../book/atlas.yaml)의 `front_matter`에 [들어가며](../../book/intro.md)와 [이 책의 구성과 학습 경로](../../book/learning-path.md)를 순서대로 등록한다. Atlas가 두 원고의 링크와 이미지를 검사하고 목차, 통합 검색과 연속 읽기에 연결한다. 두 글의 읽던 위치는 저장하고 절 번호와 진도는 첫 실습부터 센다.

[학습 메뉴](../../web/study-navigation.js)는 `frontMatterTabs: ['path']`로 기존 주소 `#path`를 유지한다. 원고에서 `learning-path.md`로 연결해도 같은 글이 열린다. [브라우저 검사](../../tests/front-matter.js)는 양방향 스크롤, 목차와 탭, 새로고침, 1.1절 번호를 확인한다.

## 한 단계가 한 주소가 되는 원칙

| 대상 | 설계 문서의 식별자 | 교재 주소 | 쓰임 |
|---|---|---|---|
| 실습 | P00 3단계 | `#book/p00-3` | 호출부와 함수의 입력을 바꾸는 자리 |
| 지식 | V03.1 | `#book/v03-1` | Kotlin 함수와 인자 |
| 촬영 장면 | `compose/p00-3/edit` | P00 3단계에 속한 영상 | 본문을 다시 그려도 같은 장면 선택 |

- 초기 ID는 [실습](../projects.md)과 [목차](../volumes.md)의 앵커를 따른다. 이미 공개한 ID는 유지하고 정렬은 파일명으로 바꾼다. 현재 계획 검사기는 1단계 명세의 앵커와 순서를 대조하므로 재정렬할 때 명세도 함께 바꾼다.
- P00 3단계의 머리말에 `prerequisites: [v03-1]`을 두고 지식 원고에 `applications: [p00-3]`을 둔다. 양쪽에 prerequisites를 넣으면 순환이 생긴다. 학습 도구의 기초 지식은 모달로 열고 닫았을 때 위치와 키보드 초점이 유지되는지 확인한다. 본문에서 전체 절로 이동했다면 응용 링크로 복귀한다.
- 파일럿은 P00의 5개 절과 실제로 연결한 기초 지식부터 싣는다. 아직 없는 절은 링크하지 않는다. 전체 설계 지도의 연결과 파일럿에서 제공되는 링크를 구분한다.
- 비교 구현은 같은 과제의 자료 선택으로 제공한다. 단계 ID와 읽기 기록은 유지하고 구현별 소스·영상·완료 검사는 분리한다. Atlas의 읽음 표시는 독자가 해당 기능을 구현하거나 검증했다는 증거로 사용하지 않는다.

## 절차와 비교 도식

설명이 있는 절차에는 `:::steps`를 쓴다. 각 항목을 YAML의 `|-`로 시작하고 첫 줄에 짧은 단계명, 다음 줄에 동작이나 확인할 결과를 적는다. [가상 기기 선택 예시](../../book/content/02-기초%20지식/02-Android%20Studio/03-실행%20기기.md)처럼 위에서 아래로 읽힌다. 가로로 이어지는 `:::flow`는 짧은 단어만으로 관계가 분명할 때 쓴다. 조건별 차이는 `:::comparison`, 오류별 확인 지점은 `:::branch`에 한 쌍씩 적는다.

## 코드와 영상

**코드**는 해당 단계에서 검증한 프로젝트 소스를 직접 읽는다. 예를 들어 패키지가 확정된 뒤 실제 `MainActivity.kt` 상대 경로를 `:::code` 블록의 file로 지정한다. 한 파일을 여러 단계가 서로 다른 상태로 쓰면 단계별 소스 묶음을 따로 둔다. 경로 예시는 `practice/p00/compose/p00-3/solution/`이다. start는 고유한 문자열이어야 하고 end는 그 뒤 첫 일치에서 멈추므로 최종 표시 범위를 대조한다. 줄 수만으로 동일성을 판단하지 않는다.

**영상**은 원고에 HTML로 삽입하지 않는다. `reader-extension.js`의 `extension.decorateArticle(article, section)`이 현재 절의 자료를 조회한다. 영상 컨트롤과 자막, 조작 순서를 담은 글, 소스 링크를 같은 절에 제공한다. 제목과 캡션은 텍스트로 넣고, 중복 렌더링과 이탈 후 재생을 확인한다. 긴 영상은 사용자가 재생할 때 불러온다. 본문에 있는 짧은 영상은 해당 장면만 재생한다. 전체 영상과 짧은 영상 모두 접기 없이 표시하고 자동으로 재생하지 않는다.

촬영 계획의 사진은 본문에서 영상 위치를 지정하는 데 쓴다. 영상이 하나면 첫 사진이 기본 미리보기다. 위치를 바꾸거나 여러 영상이 있으면 각 `clips` 항목의 `poster`에 같은 단계의 사진 ID를 적는다. 대응하는 사진이 없으면 `heading`에 영상을 넣을 소제목을 적는다. 영상과 다른 검증 자료는 `shots`의 `reference`에 링크 문구를 적으면 독자가 원할 때만 열어 볼 수 있다. 그 밖의 촬영 사진은 검수용으로 보관한다.

**전체 진행 영상**은 두 단계 이상인 프로젝트의 첫 단계에서 코드 다운로드 아래에 한 번 표시한다. 재생하면 촬영 계획의 단계와 장면 순서대로 이어진다. 각 장면이 바뀔 때 같은 이름의 한국어 VTT를 연결한다. 시간표에서 시작 시각을 누르면 그 단계의 첫 장면부터 재생한다. 옆의 ‘절 읽기’를 누르면 재생을 멈추고 해당 절로 이동한다.

영상 안의 재생 막대에는 현재 장면의 시각이, 그 아래에는 전체 누적 시각과 총길이가 나온다. 출판 함수는 검수한 MP4의 `moov/mvhd`에서 재생 길이를 읽고 프로젝트마다 0초부터 합산한다. 초 단위 반올림은 표시할 때만 한다. 예를 들어 P00 2단계는 0:09에 시작한다. 템플릿 선택 13초와 기기 준비 14초를 모두 거치므로 3단계는 0:36에 시작한다. 별도 합본 파일은 만들지 않는다.

로컬 교재를 연 Playwright CLI 세션에서 `run-code --filename=tests/playback.js`로 P00의 시간표와 실습 주소를 대조한다. 재생 속도를 높여 같은 단계 안의 장면 전환과 다음 단계 진입, 자막 교체, 영상이 화면을 벗어날 때의 정지, 실습 이동을 확인한다.

**구문 강조**는 본문과 기초 지식 팝업에서 공유한다. 원고의 코드 블록은 언어 표시를, 프로젝트 인용은 파일 확장자(.kt, .kts, .swift, .java, .xml, .sql)를 읽는다. Atlas의 Highlight.js 코어와 같은 버전의 문법 파일을 @highlightjs/cdn-assets 11.11.1의 es/languages에서 가져와 web에 보관한다. 라이선스는 리더의 highlight.LICENSE.md에 포함된다. SQLite의 `PRAGMA`는 SQL 키워드에 추가했다. 실행 로그와 자막을 인용한 `text` 블록에서는 시각, 구간을 잇는 화살표, 필드명, 숫자와 참·거짓 값을 구분한다.

실습에서는 파일 인용과 직접 적은 코드 블록 모두에 복사 버튼을 붙인다. 파일 인용은 경로와 파일명을 유지하고 직접 적은 SQL과 로그에는 각각 ‘SQL’, ‘실행 기록’을 표시한다. 로컬 교재를 연 Playwright CLI 세션에서 `run-code --filename=tests/highlighting.js`를 실행하면 본문 전체에서 강조색과 원문을 대조한다. 실습에서는 복사 버튼이 클립보드에 전달하는 문자열도 공백과 줄바꿈까지 확인한다.

## 실제로 확인한 동작과 후속 검사

| 검사 | 2단계에서 얻은 결과 |
|---|---|
| 외장 임시 폴더에서 Kotlin 한 파일을 인용한 최소 원고 변환 | 파일명과 이스케이프된 코드 본문을 얻었다. Kotlin 언어 클래스는 붙지 않았다. |
| 등록한 원본 폴더 밖으로 나가는 코드 경로 | 변환 오류가 발생했다. 소스 링크로 루트 밖 파일을 읽는 방식은 사용하지 않는다. |
| 원고의 로컬 MP4 링크, 직접 넣은 video 태그, 전용 video 블록 | 각각 링크 거부, 텍스트로 표시, 미지원 블록 오류였다. |
| 확장 JS를 지정한 기본 리더 생성 | 결과에 `reader-extension.js`와 `book-data.js`가 들어갔다. 실제 DOM 삽입과 재생은 브라우저 검사가 필요하다. |

확인한 소스 위치는 패키지의 `atlas/site.py`의 build_site·reader_files, `compiler.py`의 `_source_reader`·`_rewrite_links`, `blocks.py`의 `_code`, `static/reader.js`의 sectionArticle·showBasics와 `shared/reading-ui.js`의 bindBasics다. 후속 구현에서는 출판 함수 설치, 절과 자료의 대응, 새로 고침·뒤로 가기·스크롤 후 재생, 모바일 가로·세로 화면을 별도로 검사한다.
