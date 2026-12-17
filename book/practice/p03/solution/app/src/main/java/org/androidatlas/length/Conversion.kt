// JunyoungJung · 2026-12-17
package org.androidatlas.length

import java.math.BigDecimal
import java.math.RoundingMode

private val decimal = Regex("""[0-9]{1,12}(\.[0-9]{1,6})?""")

fun readLength(raw: String, from: LengthUnit, to: LengthUnit): Readout {
    val text = raw.trim()
    if (text.isEmpty()) return Readout("길이를 입력하세요", isError = true)
    val value = text.takeIf { decimal.matches(it) }?.toBigDecimalOrNull()
        ?: return Readout("숫자와 소수점을 확인하세요", isError = true)
    val result = convert(value, from, to)
    val shown = result.setScale(3, RoundingMode.HALF_UP)
        .stripTrailingZeros().toPlainString()
    return Readout("$shown ${to.symbol}")
}

fun convert(value: BigDecimal, from: LengthUnit, to: LengthUnit): BigDecimal =
    value.movePointRight(from.power - to.power)
