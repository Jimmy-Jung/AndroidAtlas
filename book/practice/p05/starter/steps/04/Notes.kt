// JunyoungJung · 2026-12-17
package org.androidatlas.notes

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "notes")
data class NoteRow(
    @PrimaryKey val id: Long,
    val title: String,
    val tags: String,
    @ColumnInfo(defaultValue = "0") val saves: Int = 0
) {
    fun note() = Note(id, title, tags.split(",").filter { it.isNotEmpty() }.toMutableList())
}

// 예제에서는 쉼표가 없는 고정 태그만 추가한다.
fun Note.row() = NoteRow(id, title, tags.joinToString(","))

@Dao
interface Notes {
    @Query("SELECT * FROM notes ORDER BY id")
    fun observe(): Flow<List<NoteRow>>

    @Query("UPDATE notes SET title = :title, tags = :tags, saves = saves + 1 WHERE id = :id")
    suspend fun update(id: Long, title: String, tags: String): Int
}

@Database(entities = [NoteRow::class], version = 2, exportSchema = false)
abstract class WalkDatabase : RoomDatabase() {
    abstract fun notes(): Notes
}

val addSaves = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE notes ADD COLUMN saves INTEGER NOT NULL DEFAULT 0")
    }
}

fun openNotes(context: Context) =
    Room.databaseBuilder(context, WalkDatabase::class.java, "walk.db")
        .createFromAsset("walk-v1.db")
        .addMigrations(addSaves)
        .build()
