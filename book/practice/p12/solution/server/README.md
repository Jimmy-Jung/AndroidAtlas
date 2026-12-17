<!-- JunyoungJung · 2026-12-17 -->

# 광합성 질문의 사건을 다시 보내는 서버

[TutorAtlas V4](https://github.com/Jimmy-Jung/TutorAtlas/tree/f27834fec30735794e4a1cb228841d503ad27a2b/practice/v4-streaming)의 Python 코드, 가상 수업 데이터와 의존 모듈을 포함한다. 원본의 MIT 고지는 LICENSE에 있다. Python 3.10 이상에서 프로젝트 루트를 기준으로 실행한다.

```sh
python3 -m venv .venv
.venv/bin/python -m pip install -r server/requirements.txt
.venv/bin/python server/test_gap.py
.venv/bin/python server/chat.py
```

가상 질문만 사용한다. 접수한 질문과 답변은 실행 폴더의 `.tutor-atlas/v4.db`에 남는다. 이력은 http://127.0.0.1:18042/turns 에서 읽는다. 종료는 Ctrl+C다.

기본 사건 간격은 0.7초다. AndroidAtlas용 변경은 v4_stream.py의 구독 부분에서 찾을 수 있다. 첫 구독에 한해 일반 모드에서는 첫 문구 직후 홈으로 이동하도록 4번 앞에서 2.8초 기다린다. 교재 질문에서 gap=true를 보내면 첫 구독 결과를 1·2·2·4로 바꾼다. after=2로 재구독하면 원래 3번부터 모두 보낸다. 질문과 완료·취소 계약은 원본과 같다.
