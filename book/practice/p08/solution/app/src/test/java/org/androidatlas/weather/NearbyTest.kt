// JunyoungJung · 2026-12-17
package org.androidatlas.weather

import org.junit.Assert.assertEquals
import org.junit.Test

class NearbyTest {
    @Test fun denialKeepsBusanAndGrantSelectsTheDemoCity() {
        var selected = City.BUSAN
        onPermission(false) { selected = it }
        assertEquals(City.BUSAN, selected)
        onPermission(true) { selected = it }
        assertEquals(City.SEOUL, selected)
    }
}
