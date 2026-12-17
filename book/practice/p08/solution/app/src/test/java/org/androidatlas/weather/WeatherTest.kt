// JunyoungJung · 2026-12-17
package org.androidatlas.weather

import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherTest {
    @Test fun switchingCitiesChangesTheWholeReading() {
        val seoul = Observation(City.SEOUL, 18, "2026-12-17 09:00")
        val busan = Observation(City.BUSAN, 23, "2026-12-17 09:10")
        assertEquals(seoul, observation(City.SEOUL, offline = false))
        assertEquals(busan, observation(City.BUSAN, offline = false))
        assertEquals(seoul, observation(City.SEOUL, offline = false))
    }
}
