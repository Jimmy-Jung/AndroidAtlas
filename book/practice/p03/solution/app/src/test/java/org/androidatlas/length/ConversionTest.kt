// JunyoungJung · 2026-12-17
package org.androidatlas.length

import org.junit.Assert.assertEquals
import org.junit.Test

class ConversionTest {
    private fun meters(input: String) = readLength(input, LengthUnit.CM, LengthUnit.M)

    @Test fun hundredAndZero() {
        assertEquals(Readout("1 m"), meters("100"))
        assertEquals(Readout("0 m"), meters("0"))
        assertEquals(Readout("1 m"), meters(" 100.00 "))
    }

    @Test fun emptyInput() {
        val empty = Readout("길이를 입력하세요", isError = true)
        assertEquals(empty, meters(""))
        assertEquals(empty, meters("   "))
    }

    @Test fun malformedInput() {
        val invalid = Readout("숫자와 소수점을 확인하세요", isError = true)
        for (raw in listOf("abc", "1.2.3", "-1", "1,000", "1e9", "NaN", "1.", "0.1234567", "1234567890123")) {
            assertEquals(raw, invalid, meters(raw))
        }
    }

    @Test fun reverseAndIdentity() {
        assertEquals(Readout("150 cm"), readLength("1.5", LengthUnit.M, LengthUnit.CM))
        assertEquals(Readout("1.5 cm"), readLength("1.50", LengthUnit.CM, LengthUnit.CM))
    }

    @Test fun exactConversion() {
        val exact = convert("0.05".toBigDecimal(), LengthUnit.CM, LengthUnit.M)
        assertEquals("0.0005", exact.toPlainString())
    }

    @Test fun roundingBoundary() {
        assertEquals(Readout("0 m"), meters("0.049"))
        assertEquals(Readout("0.001 m"), meters("0.05"))
        assertEquals(Readout("0.001 m"), meters("0.051"))
    }
}
