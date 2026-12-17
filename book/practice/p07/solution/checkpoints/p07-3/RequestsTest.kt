// JunyoungJung · 2026-12-17
package org.androidatlas.books

import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class RequestsTest {
    @Before fun setUp() = Dispatchers.setMain(StandardTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun cancellingStopsTheCallWithoutReportingAConnectionError() = runTest {
        val stopped = CompletableDeferred<Unit>()
        val model = SearchModel(object : Catalog {
            override suspend fun get(query: String, id: Int): Response<Page> {
                try {
                    awaitCancellation()
                } finally {
                    stopped.complete(Unit)
                }
            }
        })
        model.submit("A")
        runCurrent()
        model.cancel()
        runCurrent()
        assertTrue(stopped.isCompleted)
        assertTrue(model.state.value.cancelled)
        assertFalse(model.state.value.loading)
        assertNull(model.state.value.result)
    }

    @Test fun retryUsesTheFailedQueryWithAFreshNumberOnlyOnce() = runTest {
        val calls = mutableListOf<Pair<String, Int>>()
        val model = SearchModel(object : Catalog {
            override suspend fun get(query: String, id: Int): Response<Page> {
                calls += query to id
                if (calls.size == 1) throw java.io.IOException()
                return Response.success(Page(listOf(Book("반응형 UI"))))
            }
        })
        model.submit("B")
        runCurrent()
        assertEquals(Outcome.Disconnected, model.state.value.result)
        assertFalse(model.state.value.cancelled)
        model.retry()
        model.retry()
        runCurrent()
        assertEquals(listOf("B" to 1, "B" to 2), calls)
        assertEquals(Outcome.Found(listOf("반응형 UI")), model.state.value.result)
    }
}
