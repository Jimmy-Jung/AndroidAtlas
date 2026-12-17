// JunyoungJung · 2026-12-17
package org.androidatlas.ledger

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "entries")
data class Entry(
    val account: String,
    val delta: Long,
    @PrimaryKey(autoGenerate = true) val id: Long = 0
)

data class Balances(val spending: Long, val savings: Long)

fun balances(rows: List<Entry>) = Balances(
    5000L + rows.filter { it.account == "생활비" }.sumOf { it.delta },
    1000L + rows.filter { it.account == "저축" }.sumOf { it.delta }
)

@Dao
abstract class TransferDao {
    @Query("SELECT * FROM entries ORDER BY id")
    abstract fun history(): Flow<List<Entry>>

    @Insert
    protected abstract suspend fun post(entry: Entry): Long

    @Transaction
    open suspend fun transfer(duplicateCredit: Boolean = false) {
        val debit = post(Entry("생활비", -500))
        post(Entry("저축", 500, if (duplicateCredit) debit else 0L))
    }
}

@Database(entities = [Entry::class], version = 1, exportSchema = false)
abstract class TransferDb : RoomDatabase() {
    abstract fun transfers(): TransferDao
}
