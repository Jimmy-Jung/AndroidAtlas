// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class NoteDatabaseTest {
    @Test fun editingAChangesOneRowAndLeavesBUntouched() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, NoteDatabase::class.java).build()
        try {
            val notes: NoteStore = db.notes()
            val a = Note("A", 30000L, "key", "0.1,0.2/0.3,0.4", true)
            val b = Note("B", 30000L, "life")
            notes.save(a)
            notes.save(b)
            notes.save(a.copy(memo = "key2").undo())
            assertEquals(
                listOf(Note("A", 30000L, "key2", "0.1,0.2", true), b),
                notes.observe().first(),
            )
        } finally {
            db.close()
        }
    }
}
