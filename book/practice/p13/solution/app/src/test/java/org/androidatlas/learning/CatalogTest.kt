// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import org.junit.Assert.*
import org.junit.Test

class CatalogTest {
    private class MemoryStore : LectureStore {
        private var saved = Shelf()
        override fun read() = saved
        override fun write(shelf: Shelf) { saved = shelf }
    }

    private val store = MemoryStore()

    @Test fun firstOfflineRefreshShowsNoLectures() {
        val catalog = Catalog(store) { error("오프라인에서 서버를 호출했습니다.") }
        assertTrue(catalog.refresh(online = false).lectures.isEmpty())
    }

    @Test fun offlineAfterSyncReadsBothSavedLectures() {
        Catalog(store, ::sampleLectures).refresh(online = true)
        val reopened = Catalog(store) { error("오프라인에서 서버를 호출했습니다.") }
        val saved = reopened.refresh(online = false)
        assertEquals(listOf("A", "B"), saved.lectures.map { it.id })
    }

    @Test fun selectionFollowsIdAcrossRefreshAndRelaunch() {
        var remote = sampleLectures()
        val catalog = Catalog(store) { remote }
        catalog.refresh(online = true)
        assertEquals("A", catalog.select("A").detail?.id)
        assertEquals("B", catalog.select("B").detail?.id)
        remote = remote.reversed()
        assertEquals("B", catalog.refresh(online = true).detail?.id)
        val reopened = Catalog(store, ::sampleLectures).refresh(online = false)
        assertEquals(Lecture("B", "화면의 수명"), reopened.detail)
    }
}
