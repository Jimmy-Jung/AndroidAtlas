// JunyoungJung · 2026-12-17
package org.androidatlas.ledger

import java.time.YearMonth
import java.math.BigInteger
import org.junit.Assert.*
import org.junit.Test

class MonthTest {
    @Test fun decemberEndsAtNextYearsJanuary() {
        val december = bounds(YearMonth.of(2026, 12))
        assertEquals("2026-12-01", december.start)
        assertEquals("2027-01-01", december.until)
        assertEquals(december.until, bounds(YearMonth.of(2027, 1)).start)
    }

    @Test fun totalsUseOnlySelectedRowsAndNeverWrap() {
        assertEquals(BigInteger.ZERO, total(emptyList()))
        assertEquals(BigInteger("3000"), total(receipts.take(2)))
        assertEquals(BigInteger("700"), total(receipts.takeLast(1)))
        val huge = Expense("2026-12-31", Long.MAX_VALUE)
        assertEquals(BigInteger("18446744073709551614"), total(listOf(huge, huge)))
    }
}
