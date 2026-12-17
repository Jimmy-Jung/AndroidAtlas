// JunyoungJung · 2026-12-17
package org.androidatlas.calculator

import org.junit.Assert.*
import org.junit.Test

class CalculatorTest {
    private fun replay(keys: String) = keys.fold("0") { display, key ->
        press(display, key.toString())
    }

    @Test fun addition() = assertEquals("= 15", replay("12+3="))

    @Test fun zeroAndRecovery() {
        assertNull(calculate(8, "÷", 0))
        assertEquals(ZERO_ERROR, replay("8÷0="))
        assertEquals("0", replay("8÷0=C"))
        assertEquals("= 0", replay("0÷8="))
    }

    @Test fun inputBoundaries() {
        assertEquals("12 +", replay("012++="))
        assertEquals("= 15", replay("12+03="))
        assertEquals("= 22", replay("11+11="))
        assertEquals("2", replay("8+2=2"))
        assertEquals("123456789", replay("1234567890"))
        assertEquals("= 999999998000000001", replay("999999999×999999999="))
    }

    @Test fun integers() {
        assertEquals("= -5", replay("3−8="))
        assertEquals("= 2", replay("7÷3="))
        assertEquals("= 0", replay("0×9="))
    }
}
