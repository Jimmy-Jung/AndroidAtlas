// JunyoungJung · 2026-12-17
package org.androidatlas.ledger

import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class FakeLedgerTest {
    @Test fun failingSecondWriteLeavesTheFirstReceipt() = runBlocking {
        val ledger = FakeLedger(failOn = 2)
        ledger.insert(receipts[0])
        try {
            ledger.insert(receipts[1])
            fail("두 번째 쓰기에서 실패해야 합니다")
        } catch (expected: IOException) {
            assertEquals(listOf(Expense("2026-12-30", 1000)), ledger.saved)
        }
    }
}
