// JunyoungJung · 2026-12-17
package org.androidatlas.ledger

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import java.time.YearMonth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ExpenseTest {
    @Test fun editKeepsTheIdAndRecalculatesDecember() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(), LedgerDb::class.java
        ).build()
        try {
            val book = Expenses(db.expenses())
            val december = book.month(YearMonth.of(2026, 12))
            book.add(Expense("2026-12-30", 1000))
            book.add(Expense("2026-12-31", 2000))
            val before = december.first()
            assertEquals("3000", total(before).toString())
            assertFalse(book.edit(before.first().id, "0"))
            assertEquals(before, december.first())
            assertTrue(book.edit(before.first().id, "500"))
            val after = december.first()
            assertEquals(listOf(before.first().copy(won = 500), before.last()), after)
            assertEquals("2500", total(after).toString())
        } finally {
            db.close()
        }
    }

    @Test fun deletingNewYearsEveLeavesJanuaryUntouched() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(), LedgerDb::class.java
        ).build()
        try {
            val book = Expenses(db.expenses())
            val december = book.month(YearMonth.of(2026, 12))
            val january = book.month(YearMonth.of(2027, 1))
            book.add(Expense("2026-12-30", 500))
            book.add(Expense("2026-12-31", 2000))
            book.add(Expense("2027-01-01", 700))
            val firstDay = january.first()
            assertEquals("700", total(firstDay).toString())
            val before = december.first()
            book.delete(before.last().id)
            assertEquals(listOf(before.first()), december.first())
            assertEquals("500", total(december.first()).toString())
            assertEquals(firstDay, january.first())
            assertEquals("700", total(january.first()).toString())
        } finally {
            db.close()
        }
    }
}
