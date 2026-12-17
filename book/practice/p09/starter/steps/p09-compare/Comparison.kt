// JunyoungJung · 2026-12-17
package org.androidatlas.diary

import android.graphics.BitmapFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun Comparison(close: () -> Unit) {
    val context = LocalContext.current
    val photo = remember {
        context.assets.open("atlas-boat.png").use { BitmapFactory.decodeStream(it) }
    }
    var compose by remember { mutableStateOf(false) }
    var compact by remember { mutableStateOf(false) }
    var ink by remember { mutableStateOf(Ink()) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    val first = ink.strokes.firstOrNull()?.first()
    val count = ink.strokes.size
    val mark = listOf(sunMark, sailMark).getOrNull(count)
    val finish: (Stroke) -> Unit = { ink = ink.add(it) }

    Column(
        Modifier.fillMaxSize().background(Color(0xFFFFFBF2)).safeDrawingPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("획 비교", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
            TextButton(close) { Text("일기로") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Custom View", "Compose Canvas").forEachIndexed { i, name ->
                FilterChip(compose == (i == 1), { compose = i == 1 }, { Text(name) })
            }
        }
        Text(if (compose) "pointerInput → 상태 변경 → Canvas"
             else "onTouchEvent → invalidate → onDraw")
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                Modifier.fillMaxSize(if (compact) 0.72f else 1f)
                    .onSizeChanged { size = it }.background(Color(0xFFE6EFEB)),
            ) {
                if (compose) Drawing(photo, ink, true, finish)
                else AndroidView(
                    factory = { BoatView(it, photo) },
                    modifier = Modifier.fillMaxSize(),
                    update = { it.show(ink, finish) },
                )
            }
        }
        Text(if (first == null) "0획 · 사진에 선을 그려 보세요"
             else "${count}획 · 원본 시작 (${first.x.roundToInt()}, ${first.y.roundToInt()})")
        val fit = Fit(photo.width, photo.height, size.width, size.height)
        Text(String.format(Locale.US, "원점 (%.1f, %.1f) px  ·  배율 %.3f", fit.left, fit.top, fit.scale))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton({ compact = !compact }) { Text(if (compact) "확대" else "축소") }
            Button({ mark?.let(finish) }, enabled = mark != null) { Text("기준 획") }
            Button({ ink = ink.undo() }, enabled = count > 0) { Text("되돌리기") }
        }
    }
}
