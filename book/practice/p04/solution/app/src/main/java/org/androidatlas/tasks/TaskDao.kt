// JunyoungJung · 2026-12-17
package org.androidatlas.tasks

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY id")
    fun observe(): Flow<List<Task>>

    @Insert
    suspend fun insert(task: Task)

    @Query("UPDATE tasks SET done = NOT done WHERE id = :id")
    suspend fun toggle(id: Long)
}

@Database(entities = [Task::class], version = 1, exportSchema = false)
abstract class TaskDb : RoomDatabase() {
    abstract fun tasks(): TaskDao

    companion object {
        private var instance: TaskDb? = null

        @Synchronized
        fun get(context: Context): TaskDb {
            return instance ?: Room.databaseBuilder(
                context.applicationContext, TaskDb::class.java, "pair.db"
            ).build().also { instance = it }
        }
    }
}
