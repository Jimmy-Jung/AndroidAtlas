// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import android.content.Context
import androidx.room.Room
import java.io.Closeable
import java.io.File
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first

data class Stores(
    val lectures: LectureStore,
    val progress: (String) -> Progress,
    val notes: NoteStore,
    val questions: QuestionStore,
)

class LocalStores(private val context: Context) : Closeable {
    private val name = "replay-" + UUID.randomUUID()
    private val files = File(context.cacheDir, name).apply { check(mkdir()) }
    private val db = Room.databaseBuilder(context, NoteDatabase::class.java, name).build()
    val stores = Stores(
        FileStore(files),
        { id -> localProgress(context, id, name) },
        db.notes(),
        QuestionFile(files),
    )

    override fun close() {
        db.close()
        context.deleteDatabase(name)
        context.deleteSharedPreferences(name)
        files.deleteRecursively()
    }
}

fun fakeStores(): Stores {
    val positions = mutableMapOf<String, Long>()
    return Stores(
        object : LectureStore {
            private var shelf = Shelf()
            override fun read() = shelf
            override fun write(shelf: Shelf) { this.shelf = shelf }
        },
        { id -> Progress(id, positions::get) { key, ms -> positions[key] = ms } },
        object : NoteStore {
            private val rows = MutableStateFlow<List<Note>>(emptyList())
            override fun observe() = rows
            override suspend fun save(note: Note) {
                val others = rows.value.filterNot {
                    it.lectureId == note.lectureId && it.positionMs == note.positionMs
                }
                rows.value = (others + note).sortedWith(compareBy(Note::lectureId, Note::positionMs))
            }
        },
        object : QuestionStore {
            private var log = Dialogue()
            override fun read() = log
            override fun write(value: Dialogue) { log = value }
        },
    )
}

data class Record(
    val shelf: Shelf,
    val positions: List<Long?>,
    val notes: List<Note>,
    val log: Dialogue,
)

suspend fun replay(stores: Stores): Record = with(stores) {
    val catalog = Catalog(lectures, ::sampleLectures)
    catalog.refresh(true)
    catalog.select("A")
    progress("A").save(30000)
    notes.save(Note("A", 30000, "초안"))
    notes.save(Note("A", 30000, "키", "0.1,0.2 0.3,0.4", true))
    val desk = QuestionDesk(questions)
    desk.change { ask("A") }
    desk.change { receive(samplePiece(history("A").single())) }
    catalog.select("B")
    progress("B").save(50000)
    desk.change { show("B") }
    desk.change { receive(samplePiece(history("A").single())) }
    Record(
        catalog.refresh(false),
        listOf(progress("A").savedMs, progress("B").savedMs),
        notes.observe().first(),
        questions.read(),
    )
}
