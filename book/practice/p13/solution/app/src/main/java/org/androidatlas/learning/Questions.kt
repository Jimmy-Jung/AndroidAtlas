// JunyoungJung · 2026-12-17
package org.androidatlas.learning

data class Piece(val id: String, val turn: Int, val seq: Int, val text: String)

enum class Status { LIVE, GAP, REPLAY, DONE, STOPPED }

data class Turn(
    val id: String,
    val number: Int,
    val text: String = "",
    val last: Int = 0,
    val status: Status = Status.LIVE,
) {
    val receiving get() = status == Status.LIVE || status == Status.REPLAY
    val open get() = receiving || status == Status.GAP
    val key get() = "$id$number"
}

data class Dialogue(
    val turns: List<Turn> = emptyList(),
    val events: List<String> = emptyList(),
) {
    fun history(id: String) = turns.filter { it.id == id }

    private fun record(message: String) = copy(events = (events + message).takeLast(30))

    fun show(id: String) = record("화면 $id")

    fun ask(id: String): Dialogue {
        if (history(id).lastOrNull()?.open == true) return this
        val turn = Turn(id, history(id).size + 1)
        return copy(turns = turns + turn).record("${turn.key} 질문")
    }

    private fun update(old: Turn, next: Turn, message: String) =
        copy(turns = turns.map { if (it == old) next else it }).record("${old.key} $message")

    fun stop(id: String): Dialogue {
        val row = history(id).lastOrNull() ?: return this
        if (!row.open) return this
        return update(row, row.copy(status = Status.STOPPED), "중지")
    }

    fun reconnect(id: String): Dialogue {
        val row = history(id).lastOrNull() ?: return this
        if (row.status != Status.GAP) return this
        return update(row, row.copy(status = Status.REPLAY), "재연결 after=${row.last}")
    }

    fun receive(piece: Piece): Dialogue {
        val row = history(piece.id).lastOrNull() ?: return this
        if (row.number != piece.turn || !row.receiving || piece.seq <= row.last) return this
        if (piece.seq != row.last + 1) {
            return update(row, row.copy(status = Status.GAP), "${piece.seq} 도착 · ${row.last + 1} 누락")
        }
        val next = row.copy(
            text = row.text + piece.text,
            last = piece.seq,
            status = if (piece.seq == 4) Status.DONE else row.status,
        )
        return update(row, next, "수신 ${piece.seq}")
    }
}

interface QuestionStore {
    fun read(): Dialogue
    fun write(value: Dialogue)
}
