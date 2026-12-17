// JunyoungJung · 2026-12-17
package org.androidatlas.ledger

suspend fun saveExpense(
    day: String,
    draft: String,
    insert: suspend (Expense) -> Unit
): Boolean {
    val won = draft.wonOrNull() ?: return false
    insert(Expense(day, won))
    return true
}
