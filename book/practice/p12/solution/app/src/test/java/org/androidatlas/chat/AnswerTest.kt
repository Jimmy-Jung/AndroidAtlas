// JunyoungJung · 2026-12-17
package org.androidatlas.chat

import org.junit.Assert.*
import org.junit.Test

class AnswerTest {
    @Test fun progressAlsoCounts() {
        val first = Answer(17)
            .accept(Event(17, 1, "progress"))
            .accept(Event(17, 2, "progress"))
            .accept(Event(17, 3, "delta", "교재 42쪽을 "))
        assertEquals(3, first.seq)
        assertEquals("교재 42쪽을 ", first.text)
        assertFalse(first.done)
    }
}
