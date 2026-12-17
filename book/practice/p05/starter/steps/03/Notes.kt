// JunyoungJung · 2026-12-17
package org.androidatlas.notes

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "notes")
data class NoteRow(
    @PrimaryKey val id: Long,
    val title: String,
    val tags: String
) {
    fun note() = Note(id, title, tags.split(",").filter { it.isNotEmpty() }.toMutableList())
}

// 예제에서는 쉼표가 없는 고정 태그만 추가한다.
fun Note.row() = NoteRow(id, title, tags.joinToString(","))

@Dao
interface Notes {
    @Query("SELECT * FROM notes ORDER BY id")
    fun observe(): Flow<List<NoteRow>>

    @Query("UPDATE notes SET title = :title, tags = :tags WHERE id = :id")
    suspend fun update(id: Long, title: String, tags: String): Int
}

@Database(entities = [NoteRow::class], version = 1, exportSchema = false)
abstract class WalkDatabase : RoomDatabase() {
    abstract fun notes(): Notes
}

fun openNotes(context: Context) =
    Room.databaseBuilder(context, WalkDatabase::class.java, "walk.db")
        .createFromAsset("walk-v1.db")
        .build()
