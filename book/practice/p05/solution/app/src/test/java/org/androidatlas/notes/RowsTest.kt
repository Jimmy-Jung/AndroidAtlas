// JunyoungJung · 2026-12-17
package org.androidatlas.notes

import org.junit.Assert.*
import org.junit.Test

class RowsTest {
    @Test fun oldRowAndEditedTagsSurviveRoundTrip() {
        val old = NoteRow(1L, "아침 산책", "강변")
        val editor = Editor(old.note())
        editor.begin()
        editor.rename("겨울 산책")
        editor.addTag("눈")
        val updated = requireNotNull(editor.snapshot()).row()
        assertEquals(NoteRow(1L, "겨울 산책", "강변,눈"), updated)
        assertEquals(listOf("강변", "눈"), updated.note().tags)
        assertEquals("아침 산책", old.note().title)
        assertEquals(listOf("강변"), old.note().tags)
    }
}
