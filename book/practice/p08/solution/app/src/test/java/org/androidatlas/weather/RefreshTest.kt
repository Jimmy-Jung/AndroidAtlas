// JunyoungJung · 2026-12-17
package org.androidatlas.weather

import org.junit.Assert.*
import org.junit.Test

class RefreshTest {
    @Test fun theSameCitySharesOneWorkName() {
        assertEquals("weather-SEOUL", workName(City.SEOUL))
        assertEquals("weather-BUSAN", workName(City.BUSAN))
    }
}
