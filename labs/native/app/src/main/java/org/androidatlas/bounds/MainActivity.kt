// 정준영 · 2026-12-21
package org.androidatlas.bounds

import android.app.Activity
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

object Ink {
    init { System.loadLibrary("ink") }
    external fun measure(input: FloatArray, output: FloatArray): Int
}

private val sun = floatArrayOf(184f, 180f, 226f, 222f, 296f, 140f)
private val sail = floatArrayOf(540f, 395f, 620f, 395f, 620f, 300f)

private fun reference(input: FloatArray): FloatArray {
    val points = input.toList().chunked(2)
    return floatArrayOf(points.minOf { it[0] }, points.minOf { it[1] },
        points.maxOf { it[0] }, points.maxOf { it[1] })
}

private fun verify(): String {
    val both = sun + sail
    val expected = reference(both)
    val smaller = reference(sun)
    val out = FloatArray(4)
    repeat(1_000) {
        check(Ink.measure(both, out) == 0 && expected.contentEquals(out))
        check(Ink.measure(sun, out) == 0 && smaller.contentEquals(out))
        check(Ink.measure(floatArrayOf(), out) == 1 && smaller.contentEquals(out))
        check(Ink.measure(floatArrayOf(1f), out) == 2 && smaller.contentEquals(out))
        check(Ink.measure(floatArrayOf(Float.NaN, 2f), out) == 2 && smaller.contentEquals(out))
    }
    return "두 획  ${expected.joinToString()}\n한 획  ${smaller.joinToString()}\n빈 배열 1 · 홀수와 NaN 2\n5,000회 대조 통과"
}

class MainActivity : Activity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 180, 40, 100)
        }
        val status = TextView(this).apply {
            textSize = 17f
            text = "Kotlin과 C++ 대조 중"
        }
        column.addView(status)
        val diagram = object : View(this) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
            }
            var count = 2
            override fun onDraw(canvas: Canvas) {
                if (count == 0) return
                val scale = minOf(width / 800f, height / 540f)
                canvas.scale(scale, scale)
                val box = FloatArray(4)
                check(Ink.measure(if (count == 2) sun + sail else sun, box) == 0)
                paint.color = Color.rgb(0, 122, 96)
                paint.strokeWidth = 3f
                canvas.drawRect(box[0], box[1], box[2], box[3], paint)
                // 돛의 두 변이 경계와 겹치므로 획을 나중에 그린다.
                paint.strokeWidth = 6f
                paint.color = Color.rgb(89, 51, 191)
                val lines = listOf(sun, sail).take(count)
                for (s in lines) for (i in 2 until s.size step 2)
                    canvas.drawLine(s[i-2], s[i-1], s[i], s[i+1], paint)
            }
        }
        column.addView(android.widget.Button(this).apply {
            text = "한 획 지우기 · 다 지운 뒤 두 획 복원"
            setOnClickListener {
                diagram.count = if (diagram.count == 0) 2 else diagram.count - 1
                diagram.contentDescription = "남은 획 ${diagram.count}개"
                diagram.invalidate()
            }
        })
        column.addView(diagram, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(column)
        Thread {
            val result = verify()
            Log.i("InkBounds", result)
            runOnUiThread { status.text = result }
        }.start()
    }
}
