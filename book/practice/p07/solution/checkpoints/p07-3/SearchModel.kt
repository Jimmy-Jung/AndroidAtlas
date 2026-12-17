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
    val cancelled: Boolean = false
) {
    val canRetry get() = cancelled || result is Outcome.Disconnected || result is Outcome.Http
    val loading get() = id > 0 && result == null && !cancelled
}

class SearchModel(private val api: Catalog = catalog()) : ViewModel() {
    private var latest: Job? = null
    private val current = MutableStateFlow(SearchState())
    val state = current.asStateFlow()

    fun submit(query: String) {
        if (current.value.loading) return
        val request = SearchState(current.value.id + 1, query)
        current.value = request
        latest = viewModelScope.launch {
            val result = search(api, query, request.id)
            current.value = request.copy(result = result)
        }
    }

    fun cancel() {
        val request = current.value
        if (!request.loading) return
        current.value = request.copy(cancelled = true)
        latest?.cancel()
    }

    fun retry() {
        val request = current.value
        if (request.canRetry) submit(request.query)
    }
}
