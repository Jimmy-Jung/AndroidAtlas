// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ReplayTest {
    @Test fun localAndFakeKeepTheSameLectureHistory() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val local = LocalStores(context).use { replay(it.stores) }
        val fake = replay(fakeStores())
        assertEquals(listOf(Lecture("A", "목록의 키"), Lecture("B", "화면의 수명")), local.shelf.lectures)
        assertEquals("B", local.shelf.selectedId)
        assertEquals(listOf(30000L, 50000L), local.positions)
        assertEquals(listOf(Note("A", 30000, "키", "0.1,0.2 0.3,0.4", true)), local.notes)
        assertEquals(listOf(Turn("A", 1, "목록의 키는 ", 2)), local.log.turns)
        assertEquals(emptyList<Turn>(), local.log.history("B"))
        assertEquals(local, fake)
    }
}
