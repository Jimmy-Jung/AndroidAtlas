---
# Author: JunyoungJung · Created: 2026-12-17
id: v12-2
title: 사진과 선을 같은 Canvas에 그리기
summary: 비트맵과 Path를 그리는 순서를 바꿔 보고 좌표 변환과 클리핑이 적용되는 범위를 확인합니다.
applications: [p09-3]
related: [v12-1, v07-2]
---

해 위에 체크를 그린 뒤 원본 사진을 다시 열었습니다. 사진 파일에도 체크가 들어 있을까요? 일기 화면은 비트맵과 점 목록을 따로 읽은 뒤 같은 자리에 겹쳐 그립니다. 사진 파일에는 해만 있습니다.

## 세 점을 한 획으로 잇기

비트맵은 위치마다 색을 가진 격자입니다. Path는 이동할 지점과 이을 선을 기록합니다. 다음 함수에서 펜을 어디에 처음 내려놓는지 찾아보세요.

:::code
file: practice/p09/starter/steps/p09-3/Drawing.kt
start: 'private fun DrawScope.drawLinePath'
:::

`moveTo`가 첫 점에 도착할 때는 선이 생기지 않습니다. 체크의 아래쪽으로 한 번, 오른쪽 위로 한 번 `lineTo`를 호출합니다. `drawPath`는 이 경로를 따라 폭 14로 그립니다. 양 끝은 cap이, 꺾이는 모서리는 join이 둥글게 만듭니다. 점의 최솟값과 최댓값으로 구한 경계 밖으로도 펜 두께만큼 색이 걸치는 이유입니다.

## 같은 범위에서 변환하기

Canvas의 그리기 블록은 DrawScope에서 실행됩니다. 사진을 먼저 그리고 획을 순서대로 그리면 나중에 그린 선이 위에 보입니다. 반대로 불투명한 사진을 마지막에 그리면 점 목록에 획이 남아 있어도 화면에서는 사라집니다.

```kotlin
translate(fit.left, fit.top) {
    scale(fit.scale, pivot = Offset.Zero) {
        clipRect(0f, 0f, photo.width.toFloat(), photo.height.toFloat()) {
            drawImage(image)
            ink.strokes.forEach { drawLinePath(it) }
            drawLinePath(pending)
        }
    }
}
```

`translate`로 사진 왼쪽 위를 정하고 그 안에서 `scale`의 기준점을 (0, 0)으로 둡니다. 기본 중심을 그대로 쓰면 축소할 때 사진 왼쪽 위까지 움직입니다. 같은 배율을 선에 적용하므로 절반 크기의 사진에서는 펜 폭도 7픽셀이 됩니다.

`clipRect`는 안에서 그린 결과 중 사각형에 걸리는 부분만 남깁니다. 사진 왼쪽 끝을 따라 두꺼운 선을 그려 보면 폭의 일부가 잘리는 것을 볼 수 있습니다. 원래 점 목록은 바뀌지 않습니다. 여백에서 시작하는 동작을 무시할지 역시 입력을 받는 쪽에서 결정합니다.

[Compose의 그리기와 변환](https://developer.android.com/develop/ui/compose/graphics/draw/overview) · [P09 3단계로 돌아가기](#book/p09-3)
