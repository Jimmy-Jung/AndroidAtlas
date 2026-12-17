// JunyoungJung · 2026-12-17
package org.androidatlas.diary

data class Point(val x: Float, val y: Float)

class Fit(private val w: Int, private val h: Int, width: Int, height: Int) {
    val scale = minOf(width.toFloat() / w, height.toFloat() / h)
    val left = (width - w * scale) / 2
    val top = (height - h * scale) / 2

    fun photo(p: Point): Point? {
        val x = (p.x - left) / scale
        val y = (p.y - top) / scale
        return if (x in 0f..w.toFloat() && y in 0f..h.toFloat()) Point(x, y) else null
    }

    fun screen(p: Point) = Point(left + p.x * scale, top + p.y * scale)
}
