// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProgressTest {
    @Test
    fun openingAnotherLectureDoesNotInheritThePreviousPosition() {
        val saved = mutableMapOf<String, Long>()
        fun open(id: String) = Progress(id, saved::get, saved::set)

        open("A").save(30_000L)
        assertNull(open("B").savedMs)
        open("B").save(50_000L)

        assertEquals(30_000L, open("A").savedMs)
        assertEquals(50_000L, open("B").savedMs)
    }
}
