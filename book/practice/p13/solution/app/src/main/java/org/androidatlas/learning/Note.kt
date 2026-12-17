// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import androidx.room.Entity

@Entity(tableName = "notes", primaryKeys = ["lectureId", "positionMs"])
data class Note(
    val lectureId: String,
    val positionMs: Long,
    val memo: String = "",
    val ink: String = "",
    val bookmarked: Boolean = false,
)

fun List<Note>.openNote(id: String, ms: Long): Note =
    find { it.lectureId == id && it.positionMs == ms } ?: Note(id, ms)

data class Dot(val x: Float, val y: Float)

fun encode(strokes: List<List<Dot>>): String =
    strokes.joinToString("/") { line -> line.joinToString(" ") { "${it.x},${it.y}" } }

fun decode(ink: String): List<List<Dot>> =
    if (ink.isEmpty()) emptyList() else ink.split("/").map { line ->
        line.split(" ").map { point ->
            val (x, y) = point.split(",")
            Dot(x.toFloat(), y.toFloat())
        }
    }

fun Note.undo(): Note = copy(ink = ink.substringBeforeLast("/", ""))

fun List<Note>.reviewList(): List<Note> = filter { it.bookmarked }
