// JunyoungJung · 2026-12-17
package org.androidatlas.notes

import org.junit.Assert.*
import org.junit.Test

class SaveTest {
    @Test fun savedNoteIsIndependentOfLaterEdits() {
        val editor = Editor(sampleNote())
        editor.begin()
        editor.rename("겨울 산책")
        editor.addTag("눈")
        val saved = requireNotNull(editor.snapshot())
        editor.addTag("저녁")
        editor.cancel()
        assertEquals(1L, saved.id)
        assertEquals("겨울 산책", saved.title)
        assertEquals(listOf("강변", "눈"), saved.tags)
        assertNull(editor.snapshot())
    }
}
