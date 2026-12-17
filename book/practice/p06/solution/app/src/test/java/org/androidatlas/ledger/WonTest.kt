// JunyoungJung · 2026-12-17
package org.androidatlas.ledger

import org.junit.Assert.*
import org.junit.Test

class WonTest {
    @Test fun positiveWholeWonOnly() {
        assertEquals(1000L, "1000".wonOrNull())
        assertEquals(Long.MAX_VALUE, "9223372036854775807".wonOrNull())
        listOf("", " ", "0", "-5", "+1", "1.5", "1,000", "1원", "2 5",
            "9223372036854775808").forEach { assertNull(it, it.wonOrNull()) }
    }
}
