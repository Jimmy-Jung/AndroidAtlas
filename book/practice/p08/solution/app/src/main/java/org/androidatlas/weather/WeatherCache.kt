// JunyoungJung · 2026-12-17
package org.androidatlas.weather

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

val Context.weatherData by preferencesDataStore("weather")

data class WeatherState(val offline: Boolean, val readings: Map<City, Observation>)

class WeatherCache(private val store: DataStore<Preferences>) {
    private val offline = booleanPreferencesKey("offline")
    private fun degrees(city: City) = intPreferencesKey("${city.name}.celsius")
    private fun time(city: City) = stringPreferencesKey("${city.name}.observedAt")

    val state = store.data.map { data ->
        val readings = buildMap {
            for (city in City.entries) {
                val celsius = data[degrees(city)] ?: continue
                val observedAt = data[time(city)] ?: continue
                put(city, Observation(city, celsius, observedAt))
            }
        }
        WeatherState(data[offline] ?: false, readings)
    }

    suspend fun setOffline(enabled: Boolean) {
        store.edit { it[offline] = enabled }
    }

    suspend fun refresh(city: City): Boolean {
        var success = false
        store.edit { data ->
            val first = observation(city, data[offline] ?: false) ?: return@edit
            val next = if (data[time(city)] == null) first else when (city) {
                City.SEOUL -> Observation(city, 20, "2026-12-17 10:00")
                City.BUSAN -> Observation(city, 25, "2026-12-17 10:10")
            }
            data[degrees(city)] = next.celsius
            data[time(city)] = next.observedAt
            success = true
        }
        return success
    }
}
