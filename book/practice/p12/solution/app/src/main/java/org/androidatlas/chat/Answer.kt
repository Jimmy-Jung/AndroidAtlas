// JunyoungJung · 2026-12-17
package org.androidatlas.chat

data class Event(val turn: Long, val seq: Int, val type: String, val text: String = "")

data class Answer(
    val turn: Long,
    val seq: Int = 0,
    val text: String = "",
    val done: Boolean = false,
) {
    fun accept(event: Event): Answer {
        if (done || event.turn != turn || event.seq != seq + 1) return this
        return copy(
            seq = event.seq,
            text = if (event.type == "delta") text + event.text else text,
            done = event.type == "done",
        )
    }
}
