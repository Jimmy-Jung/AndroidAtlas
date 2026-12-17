// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import org.junit.Assert.assertEquals
import org.junit.Test

class QuestionsTest {
    @Test fun lateAChangesOnlyAWhenBothHaveTurnOne() {
        val log = Dialogue().ask("A")
            .receive(Piece("A", 1, 1, "목록"))
            .show("B")
            .receive(Piece("A", 1, 2, "의 키"))
            .ask("B")
            .receive(Piece("B", 1, 1, "화면"))

        assertEquals("목록의 키", log.history("A").single().text)
        assertEquals("화면", log.history("B").single().text)
        assertEquals(listOf("A1 질문", "A1 수신 1", "화면 B", "A1 수신 2", "B1 질문", "B1 수신 1"), log.events)
    }

    @Test fun gapResumesAfterLastContiguousPieceAndIgnoresDuplicates() {
        val first = Piece("A", 1, 1, "하나")
        val gap = Dialogue().ask("A").receive(first).receive(first)
            .receive(Piece("A", 1, 3, "셋"))
        assertEquals("하나", gap.history("A").single().text)
        assertEquals(1, gap.history("A").single().last)
        val resumed = gap.reconnect("A")
        assertEquals("A1 재연결 after=1", resumed.events.last())
        val complete = resumed.receive(first)
            .receive(Piece("A", 1, 2, "둘"))
            .receive(Piece("A", 1, 3, "셋"))
            .receive(Piece("A", 1, 4, "넷"))
        assertEquals("하나둘셋넷", complete.history("A").single().text)
        assertEquals(Status.DONE, complete.history("A").single().status)
    }

    @Test fun stopSurvivesReconnectAndOldTurnCannotAppendToNewTurn() {
        val first = Dialogue().ask("A").receive(Piece("A", 1, 1, "이전"))
        assertEquals(first, first.ask("A"))
        val stopped = first.stop("A")
        val late = Piece("A", 1, 2, "늦음")
        assertEquals(stopped, stopped.reconnect("A").receive(late))
        val next = stopped.ask("A").receive(Piece("A", 2, 1, "다음")).receive(late)
        assertEquals(listOf("이전", "다음"), next.history("A").map { it.text })
        assertEquals(Status.STOPPED, next.history("A").first().status)
    }

    @get:org.junit.Rule val folder = org.junit.rules.TemporaryFolder()

    @Test fun newReaderRecoversWaitingAAndStoppedB() {
        val store: QuestionStore = QuestionFile(folder.root)
        assertEquals(Dialogue(), store.read())
        val gap = Dialogue().ask("A").receive(Piece("A", 1, 1, "처음"))
            .receive(Piece("A", 1, 4, "끝"))
            .show("B").ask("B").stop("B")
        store.write(gap)
        val restored = QuestionFile(folder.root).read()
        assertEquals(gap, restored)
        assertEquals(restored, restored.reconnect("B"))
        assertEquals(Status.REPLAY, restored.reconnect("A").history("A").single().status)
    }

    @Test fun localStreamSkipsThreeOnceAndReplaysUsingTheCursor() {
        var log = Dialogue().ask("A")
        fun next() {
            val row = log.history("A").single()
            log = log.receive(samplePiece(row))
        }
        repeat(3) { next() }
        assertEquals(Status.GAP, log.history("A").single().status)
        assertEquals("목록의 키는 ", log.history("A").single().text)
        log = log.reconnect("A")
        repeat(2) { next() }
        assertEquals("목록의 키는 항목을 구별합니다.", log.history("A").single().text)
    }
}
