// JunyoungJung · 2026-12-17
package org.androidatlas.weather

enum class City(val label: String) {
    SEOUL("서울"), BUSAN("부산")
}

data class Observation(val city: City, val celsius: Int, val observedAt: String)

private val readings = listOf(
    Observation(City.SEOUL, 18, "2026-12-17 09:00"),
    Observation(City.BUSAN, 23, "2026-12-17 09:10")
)

fun observation(city: City, offline: Boolean): Observation? {
    if (offline) return null
    return readings.single { it.city == city }
}
