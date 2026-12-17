// JunyoungJung · 2026-12-17
package org.androidatlas.diary

import org.junit.Assert.*
import org.junit.Test

class InkTest {
    @Test fun sunMovesFromTallToWideCanvas() {
        val tall = Fit(1080, 720, 540, 800)
        assertNull(tall.photo(Point(120f, 100f)))
        val sun = tall.photo(Point(120f, 310f))!!
        assertEquals(Point(240f, 180f), sun)
        val wide = Fit(1080, 720, 900, 360)
        assertEquals(Point(300f, 90f), wide.screen(sun))
    }

    @Test fun undoLeavesOnlyTheSunMark() {
        val both = Ink().add(sunMark).add(sailMark)
        assertEquals(2, both.strokes.size)
        assertEquals(listOf(sunMark), both.undo().strokes)
        assertEquals(Ink(), both.undo().undo().undo())
    }
}
