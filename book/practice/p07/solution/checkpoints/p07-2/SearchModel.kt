// JunyoungJung · 2026-12-17
package org.androidatlas.books

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SearchState(
    val id: Int = 0,
    val query: String = "",
    val result: Outcome? = null
) {
    val loading get() = id > 0 && result == null
}

class SearchModel : ViewModel() {
    private val api = catalog()
    private val current = MutableStateFlow(SearchState())
    val state = current.asStateFlow()

    fun submit(query: String) {
        if (current.value.loading) return
        val request = SearchState(current.value.id + 1, query)
        current.value = request
        viewModelScope.launch {
            val result = search(api, query, request.id)
            current.value = request.copy(result = result)
        }
    }
}
