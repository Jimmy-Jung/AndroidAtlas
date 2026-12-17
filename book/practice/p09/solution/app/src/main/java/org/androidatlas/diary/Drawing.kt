// JunyoungJung · 2026-12-17
package org.androidatlas.diary

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.drawscope.Stroke as Pen
import androidx.compose.ui.input.pointer.pointerInput

@Composable
fun Drawing(photo: Bitmap, ink: Ink, enabled: Boolean, finish: (Stroke) -> Unit) {
    val image = remember(photo) { photo.asImageBitmap() }
    var pending by remember(photo, ink, enabled) { mutableStateOf<Stroke>(emptyList()) }
    val commit by rememberUpdatedState(finish)

    Canvas(Modifier.fillMaxSize().pointerInput(photo, ink, enabled) {
        if (!enabled) return@pointerInput
        awaitEachGesture {
            val fit = Fit(photo.width, photo.height, size.width, size.height)
            fun Offset.onPhoto() = fit.photo(Point(x, y))
            val down = awaitFirstDown()
            val start = down.position.onPhoto() ?: return@awaitEachGesture
            down.consume()
            pending = listOf(start)
            try {
                val lifted = drag(down.id) { change ->
                    change.consume()
                    change.position.onPhoto()?.let { pending = pending + it }
                }
                if (lifted && pending.size > 1) commit(pending)
            } finally {
                pending = emptyList()
            }
        }
    }) {
        val fit = Fit(photo.width, photo.height, size.width.toInt(), size.height.toInt())
        translate(fit.left, fit.top) {
            scale(fit.scale, pivot = Offset.Zero) {
                clipRect(0f, 0f, photo.width.toFloat(), photo.height.toFloat()) {
                    drawImage(image)
                    ink.strokes.forEach { drawLinePath(it) }
                    drawLinePath(pending)
                    ink.bounds()?.let { box ->
                        drawRect(
                            Color(0xFF006153), Offset(box.left, box.top),
                            Size(box.right - box.left, box.bottom - box.top),
                            style = Pen(width = 5f),
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawLinePath(line: Stroke) {
    if (line.size < 2) return
    val path = Path().apply {
        moveTo(line.first().x, line.first().y)
        for (i in 1..line.lastIndex) lineTo(line[i].x, line[i].y)
    }
    drawPath(path, Color(0xFF5C187D), style = Pen(
        width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round,
    ))
}
