// JunyoungJung · 2026-12-17
package org.androidatlas.diary

data class Bounds(val left: Float, val top: Float, val right: Float, val bottom: Float)

fun Ink.bounds(): Bounds? {
    val points = strokes.flatten()
    if (points.isEmpty()) return null
    return Bounds(
        points.minOf { it.x }, points.minOf { it.y },
        points.maxOf { it.x }, points.maxOf { it.y },
    )
}
