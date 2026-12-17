// JunyoungJung · 2026-12-17
package org.androidatlas.ledger

import java.math.BigInteger
import java.time.YearMonth

data class Bounds(val start: String, val until: String)

fun bounds(month: YearMonth) = Bounds(
    month.atDay(1).toString(),
    month.plusMonths(1).atDay(1).toString()
)

fun total(rows: List<Expense>): BigInteger =
    rows.fold(BigInteger.ZERO) { sum, row -> sum + row.won.toBigInteger() }
