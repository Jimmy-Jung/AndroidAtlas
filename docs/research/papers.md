# 영상과 단계별 실습을 설계할 때 참고한 연구

<!-- Author: JunyoungJung · Created: 2026-12-17 -->

AndroidAtlas에서는 **처음 보는 조작은 영상으로 보여 주고, 다시 찾을 정보는 본문과 스크린샷에 남긴다.** 실습은 독자가 결과를 직접 확인할 수 있는 작은 목표로 나눈다. 두 연구에서 얻은 설계 제안이며, iOS 개발자의 Android 학습 효과는 교재를 시범 운영하면서 확인해야 한다.

## 1. 처음 배우는 순간과 다시 찾는 순간

Verena Käfer, Daniel Kulesz, Stefan Wagner(2017). [What Is the Best Way For Developers to Learn New Software Tools? An Empirical Comparison Between a Text and a Video Tutorial](https://arxiv.org/pdf/1704.00074). *The Art, Science, and Engineering of Programming*, 1(2), 17. [DOI](https://doi.org/10.22152/programming-journal.org/2017/1/17)

**연구 결과**

소프트웨어공학 수업의 학부생 42명이 스프레드시트 도구 사용법을 영상, 글, 또는 두 자료로 배웠다. 글만 본 집단은 학습을 빨리 마쳤고 영상만 본 집단은 이후 과제를 빨리 수행했다. 두 시간을 합치면 차이는 작았다. 두 자료를 모두 제공받은 집단은 새 내용을 배울 때 영상을, 놓친 정보를 다시 찾을 때 글을 선호했다.

**교재 적용**

첫 실행 영상은 Android Studio에서 실행 대상을 선택하고 앱이 에뮬레이터에 뜰 때까지 보여 준다. 같은 단계의 본문에는 선택한 기기 이름, 실행 버튼 위치, 성공 화면을 남긴다. 독자가 다음 날 기기 선택 방법만 찾을 때 영상을 되감을 필요가 없도록 한다.

**해석 범위**

이 실험은 Android Studio를 다루지 않았다. 스크린샷 자체의 효과나 적정 영상 길이도 이 결과로 정할 수 없다.

## 2. 코드를 입력하기 전에 단계의 목적을 알리기

Lauren E. Margulieux, Briana B. Morrison, Adrienne Decker(2020). [Reducing withdrawal and failure rates in introductory programming with subgoal labeled worked examples](https://link.springer.com/article/10.1186/s40594-020-00222-7). *International Journal of STEM Education*, 7, 19. [DOI](https://doi.org/10.1186/s40594-020-00222-7)

**연구 결과**

프로그래밍 입문 수업 다섯 분반의 학생 265명을 분석했다. 예제의 각 단계에 목적을 표시한 집단(120명)은 기존 예제로 배운 집단(145명)보다 학습 일주일 이내에 응시한 퀴즈의 평균 점수가 높았다(48% 대 41%). 이후 응시한 시험의 평균 점수 차이(75% 대 72%)는 통계적으로 유의하지 않았다.

**교재 적용**

화면 회전 실습에서는 ‘회전 후 사라지는 입력값 확인하기 → 입력값을 복원하도록 수정하기 → 같은 조건에서 다시 회전해 비교하기’로 단계를 나눈다. 이어서 예제에 없던 선택 항목을 추가하고, 회전 후에도 선택이 유지되도록 독자가 직접 구현해 본다.

**해석 범위**

학생이 분반을 선택했고 연구진 중 한 명이 실험 집단을 가르쳤다. 이 결과만으로 경력 개발자가 같은 효과를 얻거나 응용 과제까지 독립적으로 해결할 수 있다고 단정하기 어렵다.
