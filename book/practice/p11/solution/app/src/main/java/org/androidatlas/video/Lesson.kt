// JunyoungJung · 2026-12-17
package org.androidatlas.video

enum class Lesson(val stem: String) {
    A("a"), B("b");

    val video get() = "asset:///$stem.mp4"
    val subtitle get() = "asset:///$stem.vtt"
}
