// JunyoungJung · 2026-12-17
package org.androidatlas.notes

import org.junit.Assert.*
import org.junit.Test

class EditorTest {
    @Test fun cancelKeepsOriginalWhenReopened() {
        val original = sampleNote()
        val editor = Editor(original)
        editor.begin()
        editor.rename("겨울 산책")
        editor.addTag("눈")
        val draft = requireNotNull(editor.draft)
        assertEquals(listOf("강변", "눈"), draft.tags)
        editor.cancel()
        assertNull(editor.draft)
        assertEquals("아침 산책", original.title)
        assertEquals(listOf("강변"), original.tags)
        editor.begin()
        val reopened = requireNotNull(editor.draft)
        assertEquals("아침 산책", reopened.title)
        assertEquals(listOf("강변"), reopened.tags)
    }

    @Test fun addingTagOnlyChangesDraft() {
        val editor = Editor(sampleNote())
        editor.begin()
        editor.addTag("눈")
        assertEquals(listOf("강변", "눈"), editor.draft?.tags)
        assertEquals(listOf("강변"), editor.original.tags)
    }
}
