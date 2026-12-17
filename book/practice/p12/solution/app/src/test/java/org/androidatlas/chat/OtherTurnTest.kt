// JunyoungJung · 2026-12-17
package org.androidatlas.chat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OtherTurnTest {
    @Test fun onlyTheCurrentTurnCanFinishAtFour() {
        val current = Answer(18, seq = 3, text = "강의에서 어떤 과정이 궁금한가요?")
        val foreign = Event(17, 4, "delta", "보면 뿌리는 물")
        val afterLate = current.accept(foreign)
        assertEquals(current, afterLate)

        val finished = afterLate.accept(Event(18, 4, "done"))
        assertTrue(finished.done)
        assertEquals(4, finished.seq)
        assertEquals("강의에서 어떤 과정이 궁금한가요?", finished.text)
    }
}
