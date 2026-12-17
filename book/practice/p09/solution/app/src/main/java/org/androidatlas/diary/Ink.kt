// JunyoungJung · 2026-12-17
package org.androidatlas.diary

typealias Stroke = List<Point>

val sunMark = listOf(Point(184f, 180f), Point(226f, 222f), Point(296f, 140f))
val sailMark = listOf(Point(540f, 395f), Point(620f, 395f), Point(620f, 300f))

data class Ink(val strokes: List<Stroke> = emptyList()) {
    fun add(line: Stroke) = Ink(strokes + listOf(line))
    fun undo() = Ink(strokes.dropLast(1))
}
