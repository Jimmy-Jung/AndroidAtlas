// JunyoungJung · 2026-12-17
package org.androidatlas.learning

data class Shelf(
    val lectures: List<Lecture> = emptyList(),
    val selectedId: String? = null,
) {
    val detail get() = lectures.find { it.id == selectedId }
}

interface LectureStore {
    fun read(): Shelf
    fun write(shelf: Shelf)
}

class Catalog(
    private val store: LectureStore,
    private val fetch: () -> List<Lecture>,
) {
    fun refresh(online: Boolean): Shelf {
        val saved = store.read()
        if (!online) return saved
        val rows = fetch()
        val selected = rows.find { it.id == saved.selectedId }
        return Shelf(rows, selected?.id).also(store::write)
    }

    fun select(id: String): Shelf {
        val saved = store.read()
        require(saved.lectures.any { it.id == id })
        return saved.copy(selectedId = id).also(store::write)
    }
}
