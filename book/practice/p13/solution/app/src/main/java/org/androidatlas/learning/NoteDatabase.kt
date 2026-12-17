// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

interface NoteStore {
    fun observe(): Flow<List<Note>>
    suspend fun save(note: Note)
}

@Dao
interface NoteDao : NoteStore {
    @Query("SELECT * FROM notes ORDER BY lectureId, positionMs")
    override fun observe(): Flow<List<Note>>

    @Upsert
    override suspend fun save(note: Note)
}

@Database(entities = [Note::class], version = 1, exportSchema = false)
abstract class NoteDatabase : RoomDatabase() {
    abstract fun notes(): NoteDao

    companion object {
        private var instance: NoteDatabase? = null

        @Synchronized
        fun open(context: Context): NoteDatabase = instance ?: Room.databaseBuilder(
            context.applicationContext, NoteDatabase::class.java, "notes.db"
        ).build().also { instance = it }
    }
}
