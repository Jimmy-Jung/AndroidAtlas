// JunyoungJung · 2026-12-17
package org.androidatlas.chat

import org.junit.Assert.*
import org.junit.Test

class ReplayTest {
    @Test fun duplicateAndGap() {
        val second = Event(17, 2, "progress")
        val fourth = Event(17, 4, "delta", "보면 뿌리는 물")
        val partial = Answer(17)
            .accept(Event(17, 1, "progress"))
            .accept(second).accept(second).accept(fourth)
        assertEquals(2, partial.seq)
        assertEquals("", partial.text)

        val resumed = partial.accept(Event(17, 3, "delta", "교재 42쪽을 "))
            .accept(fourth).accept(fourth)
        assertEquals(4, resumed.seq)
        assertEquals("교재 42쪽을 보면 뿌리는 물", resumed.text)
    }
}
