// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import kotlinx.coroutines.delay

fun samplePiece(row: Turn): Piece {
    require(row.receiving)
    val words = when (row.id) {
        "A" -> listOf("목록의 ", "키는 ", "항목을 ", "구별합니다.")
        "B" -> listOf("화면이 ", "사라져도 ", "기록은 ", "남습니다.")
        else -> error("강의 자료 없음")
    }
    val skip = row.id == "A" && row.status == Status.LIVE && row.last == 2
    val seq = if (skip) 4 else row.last + 1
    return Piece(row.id, row.number, seq, words[seq - 1])
}

suspend fun delayedPiece(row: Turn): Piece {
    val late = row.id == "A" && row.last == 1
    delay(if (late) 6000L else 650L)
    return samplePiece(row)
}
