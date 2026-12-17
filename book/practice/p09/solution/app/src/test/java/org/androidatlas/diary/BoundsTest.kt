// JunyoungJung · 2026-12-17
package org.androidatlas.diary

import org.junit.Assert.*
import org.junit.Test

class BoundsTest {
    @Test fun rectangleFollowsTheRemainingPoints() {
        val both = Ink().add(sunMark).add(sailMark)
        assertEquals(Bounds(184f, 140f, 620f, 395f), both.bounds())
        assertEquals(Bounds(184f, 140f, 296f, 222f), both.undo().bounds())
        assertNull(both.undo().undo().bounds())
    }
}
