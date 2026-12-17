// JunyoungJung · 2026-12-17
package org.androidatlas.learning

data class Lecture(val id: String, val title: String)

fun sampleLectures() = listOf(
    Lecture("A", "목록의 키"),
    Lecture("B", "화면의 수명"),
)
