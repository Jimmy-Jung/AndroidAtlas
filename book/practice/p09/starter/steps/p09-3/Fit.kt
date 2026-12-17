// JunyoungJung · 2026-12-17
package org.androidatlas.diary

data class Point(val x: Float, val y: Float)

class Fit(
    private val sourceWidth: Int,
    private val sourceHeight: Int,
    viewportWidth: Int,
    viewportHeight: Int,
) {
    val scale = minOf(viewportWidth.toFloat() / sourceWidth, viewportHeight.toFloat() / sourceHeight)
    val left = (viewportWidth - sourceWidth * scale) / 2
    val top = (viewportHeight - sourceHeight * scale) / 2

    fun photo(p: Point): Point? {
        val x = (p.x - left) / scale
        val y = (p.y - top) / scale
        val inside = x in 0f..sourceWidth.toFloat() && y in 0f..sourceHeight.toFloat()
        return if (inside) Point(x, y) else null
    }

    fun screen(p: Point) = Point(left + p.x * scale, top + p.y * scale)
}
