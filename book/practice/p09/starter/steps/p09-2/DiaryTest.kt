// JunyoungJung · 2026-12-17
package org.androidatlas.diary

import org.junit.Assert.*
import org.junit.Test

class DiaryTest {
    @Test fun cancelAfterPickingKeepsThePhoto() {
        val picked = Diary<String>().pick("content://album/1") { "배" }
        assertEquals("배", picked.photo)
        val canceled = picked.pick(null) { error("취소하면 읽지 않는다") }
        assertEquals("배", canceled.photo)
        assertEquals("선택을 취소했습니다.", canceled.message)
    }

    @Test fun inaccessibleSelectionPreservesPreviousPhotoAndAllowsRetry() {
        val failed = Diary("배").pick("content://album/2") { throw SecurityException() }
        assertEquals("배", failed.photo)
        assertTrue(failed.message.contains("권한"))
        assertEquals("섬", failed.pick("content://album/3") { "섬" }.photo)
    }

    @Test fun brokenCopyIsDifferentFromAnEmptyDiaryAndCanBeReplaced() {
        assertEquals(Diary<String>(), restore<String> { null })
        assertEquals("배", restore { "배" }.photo)
        val broken = restore<String> { throw java.io.IOException() }
        assertNull(broken.photo)
        assertTrue(broken.message.contains("보관한 사진"))
        val canceled = broken.pick(null) { error("읽지 않는다") }
        assertEquals("배", canceled.pick("content://album/1") { "배" }.photo)
    }
}
