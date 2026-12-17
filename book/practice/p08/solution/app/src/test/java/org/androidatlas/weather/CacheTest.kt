// JunyoungJung · 2026-12-17
package org.androidatlas.weather

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class CacheTest {
    @get:Rule val folder = TemporaryFolder()

    private fun withCache(check: suspend (WeatherCache) -> Unit) = runBlocking {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val cache = WeatherCache(PreferenceDataStoreFactory.create(scope = scope) {
                folder.root.resolve("test.preferences_pb")
            })
            check(cache)
        } finally {
            scope.coroutineContext.job.cancelAndJoin()
        }
    }

    @Test fun offlineKeepsOnlyTheSelectedCitysLastReading() = withCache { cache ->
        cache.setOffline(true)
        assertFalse(cache.refresh(City.SEOUL))
        assertNull(cache.state.first().readings[City.SEOUL])
        cache.setOffline(false)
        assertTrue(cache.refresh(City.SEOUL))
        cache.setOffline(true)
        assertFalse(cache.refresh(City.SEOUL))
        val saved = cache.state.first().readings
        assertEquals(Observation(City.SEOUL, 18, "2026-12-17 09:00"), saved[City.SEOUL])
        assertNull(saved[City.BUSAN])
    }

    @Test fun refreshingSeoulAfterBusanChangesOnlySeoul() = withCache { cache ->
        cache.refresh(City.SEOUL)
        cache.setOffline(true)
        cache.setOffline(false)
        cache.refresh(City.BUSAN)
        cache.refresh(City.SEOUL)
        val saved = cache.state.first().readings
        assertEquals(Observation(City.SEOUL, 20, "2026-12-17 10:00"), saved[City.SEOUL])
        assertEquals(Observation(City.BUSAN, 23, "2026-12-17 09:10"), saved[City.BUSAN])
    }
}
