// JunyoungJung · 2026-12-17
package org.androidatlas.books

import io.reactivex.rxjava3.core.Single
import io.reactivex.rxjava3.schedulers.TestScheduler
import java.util.concurrent.TimeUnit.MILLISECONDS
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response

class RxRequestsTest {
    private val clock = TestScheduler()

    @Test fun sameQueryKeepsTheRevisedEditionWhenBothArrive() {
        val model = RxSearchModel(RxCatalog { _, id ->
            val title = if (id == 1) "초판" else "개정판"
            Single.just(Response.success(Page(listOf(Book(title)))))
                .delay(if (id == 1) 3000 else 450, MILLISECONDS, clock)
        }, clock)
        model.submit("Kotlin")
        clock.advanceTimeBy(800, MILLISECONDS)
        model.submit("Kotlin")
        clock.advanceTimeBy(2200, MILLISECONDS)
        assertEquals(Outcome.Found(listOf("개정판")), model.state.value.result)
        assertEquals(
            listOf("요청 #1 Kotlin", "요청 #2 Kotlin", "응답 #2 표시", "응답 #1 제외"),
            model.state.value.events
        )
    }

    @Test fun cancelDisposesTheCurrentCallAndRetryUsesANewNumber() {
        val calls = mutableListOf<Pair<String, Int>>()
        var stopped = false
        val model = RxSearchModel(RxCatalog { query, id ->
            calls += query to id
            if (id == 1) Single.never<Response<Page>>().doOnDispose { stopped = true }
            else Single.just(Response.success(Page(listOf(Book("Android 첫걸음")))))
        }, clock)
        model.submit("A")
        model.cancel()
        assertTrue(stopped)
        assertTrue(model.state.value.cancelled)
        assertNull(model.state.value.result)
        model.retry()
        model.retry()
        clock.triggerActions()
        assertEquals(listOf("A" to 1, "A" to 2), calls)
        assertEquals(Outcome.Found(listOf("Android 첫걸음")), model.state.value.result)
    }

    @Test fun connectionFailureCanBeRetriedWithoutCancellingOlderResults() {
        val model = RxSearchModel(RxCatalog { query, id ->
            when (id) {
                1 -> Single.just(Response.success(Page(listOf(Book("Android 첫걸음")))))
                    .delay(3000, MILLISECONDS, clock)
                2 -> Single.error(java.io.IOException())
                else -> Single.just(Response.success(Page(listOf(Book(query)))))
            }
        }, clock)
        model.submit("A")
        model.submit("B")
        clock.triggerActions()
        assertEquals(Outcome.Disconnected, model.state.value.result)
        model.retry()
        clock.advanceTimeBy(3000, MILLISECONDS)
        assertEquals(Outcome.Found(listOf("B")), model.state.value.result)
        assertEquals("응답 #1 제외", model.state.value.events.last())
    }
}
