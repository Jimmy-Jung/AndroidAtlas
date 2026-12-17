// JunyoungJung · 2026-12-17
package org.androidatlas.diary

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class InkFileTest {
    @get:Rule val dir = TemporaryFolder()

    @Test fun reopenAfterUndoRestoresOnlyMarksForThisPhoto() {
        val photo = dir.newFile("diary.png").apply { writeText("배") }
        val both = Ink().add(sunMark).add(sailMark)
        val file = InkFile(photo)
        file.save(both)
        file.save(both.undo())
        assertEquals(Ink().add(sunMark), InkFile(photo).read())
        photo.writeText("산")
        assertEquals(Ink(), InkFile(photo).read())
    }
}
