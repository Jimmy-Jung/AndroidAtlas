// JunyoungJung · 2026-12-17
package org.androidatlas.ledger

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class SaveTest {
    @Test fun onlyValidReceiptsAreStored() = runBlocking {
        val ledger = FakeLedger()
        val day = receipts.first().day
        listOf("", "0", "1.5", "-2000", "x").forEach {
            assertFalse(saveExpense(day, it, ledger::insert))
        }
        for (row in receipts) {
            assertTrue(saveExpense(row.day, row.won.toString(), ledger::insert))
        }
        assertEquals(receipts, ledger.saved)
    }
}
