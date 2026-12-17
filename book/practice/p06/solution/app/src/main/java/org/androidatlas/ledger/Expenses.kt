// JunyoungJung · 2026-12-17
package org.androidatlas.ledger

import java.time.YearMonth

class Expenses(private val dao: ExpenseDao) {
    suspend fun add(row: Expense) = dao.insert(row)

    fun month(month: YearMonth) = bounds(month).let {
        dao.observe(it.start, it.until)
    }

    suspend fun edit(id: Long, draft: String): Boolean {
        val won = draft.wonOrNull() ?: return false
        check(dao.change(id, won) == 1)
        return true
    }

    suspend fun delete(id: Long) {
        check(dao.delete(id) == 1)
    }
}
