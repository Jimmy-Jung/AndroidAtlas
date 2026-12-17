// JunyoungJung · 2026-12-17
package org.androidatlas.books

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

data class SearchState(
    val id: Int = 0,
    val query: String = "",
    val result: Outcome? = null,
    val cancelled: Boolean = false,
    val events: List<String> = emptyList()
) {
    fun record(event: String) = copy(events = (events + event).takeLast(6))

    val canRetry get() = cancelled || result is Outcome.Disconnected || result is Outcome.Http
    val loading get() = id > 0 && result == null && !cancelled
}

class SearchModel(private val api: Catalog = catalog()) : ViewModel() {
    private var latest: Job? = null
    private val current = MutableStateFlow(SearchState())
    val state = current.asStateFlow()

    fun submit(query: String) {
        val previous = current.value
        val id = previous.id + 1
        current.value = SearchState(id, query, events = previous.events).record("요청 #$id $query")
        latest = viewModelScope.launch {
            val result = search(api, query, id)
            val screen = current.value
            val event = if (result == Outcome.Disconnected) "통신 실패" else "응답"
            current.value = if (screen.id == id && screen.loading) {
                screen.copy(result = result).record("$event #$id 표시")
            } else {
                screen.record("$event #$id 제외")
            }
        }
    }

    fun cancel() {
        val request = current.value
        if (!request.loading) return
        current.value = request.copy(cancelled = true).record("취소 #${request.id}")
        latest?.cancel()
    }

    fun retry() {
        val request = current.value
        if (request.canRetry) submit(request.query)
    }
}
