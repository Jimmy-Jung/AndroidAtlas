// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import java.io.File
import java.io.IOException

// 탭과 줄바꿈이 없는 실습용 고정 문장만 기록한다.
class QuestionFile(directory: File) : QuestionStore {
    private val file = File(directory, "questions.tsv")
    private val pending = File(directory, "questions.pending")

    override fun read(): Dialogue {
        if (!file.exists()) return Dialogue()
        val turns = mutableListOf<Turn>()
        val events = mutableListOf<String>()
        try {
            file.forEachLine { line ->
                val fields = line.split('\t')
                if (fields.size == 2 && fields[0] == "event") {
                    events.add(fields[1])
                } else {
                    require(fields.size == 5)
                    val (id, number, last, status, text) = fields
                    turns.add(Turn(id, number.toInt(), text, last.toInt(), Status.valueOf(status)))
                }
            }
        } catch (error: IllegalArgumentException) {
            throw IOException("질문 기록 형식 오류", error)
        }
        return Dialogue(turns, events)
    }

    override fun write(value: Dialogue) {
        pending.bufferedWriter().use { out ->
            for (row in value.turns) {
                with(row) { out.write("$id\t$number\t$last\t$status\t$text\n") }
            }
            for (event in value.events) out.write("event\t$event\n")
        }
        if (!pending.renameTo(file)) throw IOException("질문 기록 교체 실패")
    }
}
