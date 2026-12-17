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

    @Test fun lateAIsDeliveredButDoesNotReplaceB() = runTest {
        val arrivals = mutableListOf<Int>()
        val model = SearchModel(object : Catalog {
            override suspend fun get(query: String, id: Int): Response<Page> {
                delay(if (query == "A") 3000 else 300)
                arrivals += id
                return Response.success(Page(listOf(Book(query))))
            }
        })
        model.submit("A")
        runCurrent()
        model.submit("B")
        runCurrent()
        advanceTimeBy(300)
        runCurrent()
        assertEquals(Outcome.Found(listOf("B")), model.state.value.result)
        advanceUntilIdle()
        assertEquals(listOf(2, 1), arrivals)
        assertEquals("B", model.state.value.query)
        assertEquals(Outcome.Found(listOf("B")), model.state.value.result)
    }

    @Test fun revisedEditionSurvivesLateFirstEditionOfTheSameQuery() = runTest {
        val model = SearchModel(object : Catalog {
            override suspend fun get(query: String, id: Int): Response<Page> {
                delay(if (id == 1) 3000 else 450)
                val title = if (id == 1) "초판" else "개정판"
                return Response.success(Page(listOf(Book(title))))
            }
        })
        model.submit("Kotlin")
        runCurrent()
        advanceTimeBy(800)
        model.submit("Kotlin")
        advanceUntilIdle()
        assertEquals(Outcome.Found(listOf("개정판")), model.state.value.result)
        assertEquals(2, model.state.value.id)
        assertEquals(
            listOf("요청 #1 Kotlin", "요청 #2 Kotlin", "응답 #2 표시", "응답 #1 제외"),
            model.state.value.events
        )
    }
}
