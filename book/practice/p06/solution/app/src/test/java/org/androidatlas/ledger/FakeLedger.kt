// JunyoungJung · 2026-12-17
package org.androidatlas.ledger

import java.io.IOException

val receipts = listOf(
    Expense("2026-12-30", 1000),
    Expense("2026-12-31", 2000),
    Expense("2027-01-01", 700)
)

class FakeLedger(private val failOn: Int? = null) {
    val saved = mutableListOf<Expense>()
    private var writes = 0

    suspend fun insert(row: Expense) {
        if (++writes == failOn) throw IOException("저장 실패")
        saved.add(row)
    }
}
