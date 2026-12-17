// JunyoungJung · 2026-12-17
package org.androidatlas.notes

import org.junit.Assert.*
import org.junit.Test

class SearchTest {
    @Test fun clearingAnEmptySearchRestoresSortedNotes() {
        val all = listOf(NoteRow(1, "겨울 산책", "강변,눈"), NoteRow(2, "가을 소풍", "단풍"))
        assertEquals(listOf(all.first()), visible(all, true, "산책"))
        assertTrue(visible(all, true, "강변").isEmpty())
        assertEquals(listOf(all.last(), all.first()), visible(all, true, ""))
        assertEquals(listOf(1L, 2L), visible(all, false, "").map { it.id })
    }
}
