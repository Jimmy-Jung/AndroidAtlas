---
# Author: 정준영 · Created: 2026-12-21
id: v07-3
title: 화면을 닫은 뒤에도 Fragment가 남는 경우
summary: 같은 Fragment에 새 뷰가 연결될 때 입력 횟수와 클릭 처리가 어떻게 이어지는지 관찰합니다.
applications: [p04-3]
---

[할 일 목록에서 상세로 갔다 돌아오면](#book/p04-3) 작성하던 제목이 남습니다. 입력 위젯이 계속 살아 있어야만 가능한 일일까요? P04는 선택한 ID에 따라 화면을 구성합니다. 이번에는 별도 앱에서 **표시하는 뷰만 교체**해도 같은 결과가 나오는지 확인합니다.

UIKit에서 화면을 담당하는 컨트롤러와 그 아래 뷰를 구별한 경험을 떠올려 보세요. Android의 Fragment는 자기 수명과 별도로 뷰의 수명을 관리합니다. 이 차이를 놓치면 예전 뷰에 결과를 쓰거나 새 화면을 열 때마다 이전 구독까지 함께 실행할 수 있습니다.

## 입력한 다음 닫고 다시 열기

[RuntimeLab](https://github.com/Jimmy-Jung/AndroidAtlas/tree/main/labs/runtime) 디버그 앱에서 두 줄이 0일 때 ‘12 + 입력’을 한 번 누릅니다. Logcat에 `tag:RuntimeLab`을 입력하고 `Fragment.createView`의 `f`와 `compose`를 적어 두세요. ‘화면 닫기 / 열기’를 한 번 누르면 아래쪽 입력 버튼과 두 표시창이 사라집니다. 다시 누르기 전에 어느 번호가 달라질지 예상해 보세요.

```kotlin
if (fragment.isDetached) change.attach(fragment) else change.detach(fragment)
change.commitNow()
```

`MainActivity`의 버튼은 Fragment를 `detach`한 뒤, 다음 클릭에서 `attach`합니다. 두 번의 클릭은 서로 다른 트랜잭션입니다. `commitNow`가 그때마다 해당 변경을 동기적으로 적용합니다. 화면을 닫았을 때 `Fragment.destroyView`가 찍혀도 여기서는 `Fragment.destroy`까지 가지 않았습니다.

| 시점 | Fragment 표시 `f` | ComposeView 표시 `compose` |
| --- | --- | --- |
| 처음 생성 | `cf7d9f4` | `111247185` |
| 닫고 다시 연 뒤 | `cf7d9f4` | `265767332` |

번호는 객체의 `identityHashCode`를 출력한 값이므로 다음 실행에서는 달라집니다. 번호만 비교하지 말고 사이에 `Fragment.create`가 다시 찍혔는지도 확인합니다. 입력 횟수 `count`는 Fragment의 프로퍼티입니다. 새 뷰는 같은 Fragment에서 1을 읽어 `12 + (1)`을 표시했습니다.

## 중복을 찾는 두 번째 입력

다시 열린 화면에서 입력을 딱 한 번 누르세요. 두 줄 모두 `12 + (2)`가 되어야 합니다. 값이 두 번 늘었다면 `tap #2`와 `tap #3`이 연달아 찍혔는지, 새 뷰를 만들 때 관찰자를 어디에 등록했는지 확인하세요. 이 예제에서는 새 버튼을 만들 때 그 버튼에 리스너 하나를 붙입니다.

뷰를 참조하는 관찰자는 `viewLifecycleOwner`에 맞추고, Fragment의 필드에 보관한 뷰 바인딩은 `onDestroyView`에서 놓습니다. 입력을 보존하려고 이미 화면에서 사라진 뷰까지 보관하면 교체한 뒤에도 옛 화면이 남을 수 있습니다. 회전으로 Fragment까지 교체되는 경우는 [복원 실험](#book/v18-4)에서 따로 살펴보세요.

[Fragment와 뷰의 수명](https://developer.android.com/guide/fragments/lifecycle) · [연결과 분리](https://developer.android.com/guide/fragments/transactions) · [P04 상세 화면으로 돌아가기](#book/p04-3)
