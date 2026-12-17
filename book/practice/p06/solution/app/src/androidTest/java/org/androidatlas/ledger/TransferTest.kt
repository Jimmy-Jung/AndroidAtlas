// JunyoungJung · 2026-12-17
package org.androidatlas.ledger

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class TransferTest {
    @Test fun sendsFiveHundred() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(), TransferDb::class.java
        ).build()
        try {
            val dao = db.transfers()
            assertEquals(Balances(5000, 1000), balances(dao.history().first()))
            dao.transfer()
            val rows = dao.history().first()
            assertEquals(listOf(Entry("생활비", -500, 1), Entry("저축", 500, 2)), rows)
            assertEquals(Balances(4500, 1500), balances(rows))
        } finally {
            db.close()
        }
    }

    @Test fun duplicateCreditRestoresBothAccountsAndAllRows() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(), TransferDb::class.java
        ).build()
        try {
            val dao = db.transfers()
            dao.transfer()
            val before = dao.history().first()
            try {
                dao.transfer(duplicateCredit = true)
                fail("입금 기록에서 키가 충돌해야 합니다")
            } catch (expected: SQLiteConstraintException) {
                val after = dao.history().first()
                assertEquals(Balances(4500, 1500), balances(after))
                assertEquals(before, after)
            }
        } finally {
            db.close()
        }
    }
}
