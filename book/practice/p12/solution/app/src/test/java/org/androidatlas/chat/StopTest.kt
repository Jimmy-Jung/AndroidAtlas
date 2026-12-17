// JunyoungJung · 2026-12-17
package org.androidatlas.chat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StopTest {
    @Test fun stopFreezesTheLastDisplayedPrefix() {
        val partial = Answer(17, seq = 3, text = "교재 42쪽을 ")
        val stopped = partial.stop()
        assertTrue(stopped.stopped)
        val late = Event(17, 4, "delta", "보면 뿌리는 물")
        assertEquals(stopped, stopped.accept(late))
    }
}
