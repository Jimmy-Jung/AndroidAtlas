// JunyoungJung · 2026-12-17
package org.androidatlas.ledger

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "expenses", indices = [Index("day")])
data class Expense(
    val day: String,
    val won: Long,
    @PrimaryKey(autoGenerate = true) val id: Long = 0
)

@Dao
interface ExpenseDao {
    @Insert
    suspend fun insert(expense: Expense)

    @Query("""
        SELECT * FROM expenses
        WHERE day >= :start AND day < :until
        ORDER BY day, id
    """)
    fun observe(start: String, until: String): Flow<List<Expense>>
}

@Database(entities = [Expense::class], version = 1, exportSchema = false)
abstract class LedgerDb : RoomDatabase() {
    abstract fun expenses(): ExpenseDao

    companion object {
        private var instance: LedgerDb? = null

        @Synchronized
        fun get(context: Context): LedgerDb =
            instance ?: Room.databaseBuilder(
                context.applicationContext, LedgerDb::class.java, "ledger.db"
            ).build().also { instance = it }
    }
}
