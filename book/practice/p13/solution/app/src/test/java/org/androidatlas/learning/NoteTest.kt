// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import org.junit.Assert.*
import org.junit.Test

class NoteTest {
    @Test fun editingOpensOnlyTheMatchingLectureAndMillisecond() {
        val saved = Note("A", 30000L, memo = "key", bookmarked = true)
        val rows = listOf(saved)
        assertEquals(saved, rows.openNote("A", 30000L))
        assertEquals(Note("B", 30000L), rows.openNote("B", 30000L))
        assertEquals(Note("A", 30001L), rows.openNote("A", 30001L))
    }

    @Test fun undoAfterSavingDropsExactlyOneStroke() {
        val first = listOf(Dot(.1f, .2f), Dot(.3f, .4f))
        val second = listOf(Dot(.5f, .6f), Dot(.7f, .8f))
        val saved = Note("A", 30000L, "key", encode(listOf(first, second)), true)
        val edited = saved.copy(memo = "key2").undo()
        assertEquals(listOf(first), decode(edited.ink))
        assertEquals(Note("A", 30000L, "key2", "", true), edited.undo().undo())
    }

    @Test fun reviewKeepsTheSavedLectureAndPositionEvenWhenProgressChanges() {
        val a = Note("A", 30000L, bookmarked = true)
        val b = Note("B", 30000L, bookmarked = true)
        val rows = listOf(a, Note("A", 50000L), b)
        assertEquals(listOf(a, b), rows.reviewList())
        assertEquals("A" to 30000L, rows.reviewList().first().let { it.lectureId to it.positionMs })
    }
}
