// JunyoungJung · 2026-12-17
package org.androidatlas.tasks

import android.app.Application
import androidx.lifecycle.*
import java.io.Serializable
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class Panel(
    val draft: String = "",
    val pending: Boolean = false,
    val selected: Long? = null,
    val reject: Boolean = false
) : Serializable

data class Board(val rows: List<Task>, val panel: Panel) {
    val left get() = rows.count { !it.done }
    val visible get() = if (panel.pending) rows.filterNot { it.done } else rows
    val detail get() = rows.find { it.id == panel.selected }
}

class TaskModel(app: Application, saved: SavedStateHandle) : AndroidViewModel(app) {
    private val panel = saved.getMutableStateFlow("panel", Panel())
    private val dao = TaskDb.get(app).tasks()
    private val rows = dao.observe()

    val board = combine(rows, panel) { list, ui -> Board(list, ui) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),
            Board(emptyList(), panel.value))

    fun edit(value: String) { panel.update { it.copy(draft = value) } }
    fun filter(value: Boolean) { panel.update { it.copy(pending = value) } }
    fun open(id: Long) { panel.update { it.copy(selected = id) } }
    fun close() { panel.update { it.copy(selected = null) } }
    fun arm() { panel.update { it.copy(reject = !it.reject) } }

    fun add() {
        val title = panel.value.draft.trim()
        if (title.isEmpty()) return
        viewModelScope.launch { dao.insert(Task(title = title)) }
        edit("")
    }

    fun check(task: Task) {
        if (panel.value.reject) {
            arm()
            return
        }
        viewModelScope.launch { dao.toggle(task.id) }
    }
}
