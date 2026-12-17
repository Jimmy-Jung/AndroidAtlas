// JunyoungJung · 2026-12-17
package org.androidatlas.diary

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View

class BoatView(context: Context, private val photo: Bitmap) : View(context) {
    private val frame = RectF(0f, 0f, photo.width.toFloat(), photo.height.toFloat())
    private val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF5C187D.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 14f
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val border = Paint(pen).apply {
        color = 0xFF006153.toInt()
        strokeWidth = 5f
    }
    private var ink = Ink()
    private var pending = mutableListOf<Point>()
    private lateinit var finish: (Stroke) -> Unit

    fun show(next: Ink, commit: (Stroke) -> Unit) {
        finish = commit
        if (ink != next) {
            ink = next
            pending.clear()
            invalidate()
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val fit = Fit(photo.width, photo.height, width, height)
        val point = fit.photo(Point(event.x, event.y))
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> pending = mutableListOf(point ?: return false)
            MotionEvent.ACTION_MOVE -> if (pending.isNotEmpty() && point != null) pending.add(point)
            MotionEvent.ACTION_UP -> {
                if (pending.size > 1) finish(pending.toList())
                pending.clear()
            }
            MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_CANCEL -> pending.clear()
        }
        invalidate()
        return true
    }

    override fun onDraw(canvas: Canvas) {
        val fit = Fit(photo.width, photo.height, width, height)
        canvas.save()
        canvas.translate(fit.left, fit.top)
        canvas.scale(fit.scale, fit.scale)
        canvas.clipRect(frame)
        canvas.drawBitmap(photo, null, frame, null)
        fun draw(line: Stroke) {
            if (line.size < 2) return
            val path = Path()
            path.moveTo(line.first().x, line.first().y)
            for (i in 1..line.lastIndex) path.lineTo(line[i].x, line[i].y)
            canvas.drawPath(path, pen)
        }
        ink.strokes.forEach { draw(it) }
        draw(pending)
        ink.bounds()?.let { canvas.drawRect(it.left, it.top, it.right, it.bottom, border) }
        canvas.restore()
    }
}
