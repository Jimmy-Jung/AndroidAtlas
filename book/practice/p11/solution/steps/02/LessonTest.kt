// JunyoungJung · 2026-12-17
package org.androidatlas.video

import org.junit.Assert.assertEquals
import org.junit.Test

class LessonTest {
    @Test fun switchingToBOpensItsOwnVideo() {
        assertEquals("asset:///a.mp4", Lesson.A.item().localConfiguration?.uri.toString())
        assertEquals("asset:///b.mp4", Lesson.B.item().localConfiguration?.uri.toString())
    }
}
