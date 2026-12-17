// JunyoungJung · 2026-12-17
package org.androidatlas.notes

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class Notebook(app: Application) : AndroidViewModel(app) {
    private val db = openNotes(app)
    private val notes = db.notes()
    val rows = notes.observe()

    private val sort = Sort(app)
    val byTitle = sort.byTitle

    fun toggleOrder() {
        viewModelScope.launch { sort.toggle() }
    }

    var selected by mutableStateOf<Long?>(null)
    var editor by mutableStateOf<Editor?>(null)
        private set
    var writing by mutableStateOf(false)
        private set
    var error by mutableStateOf(false)
        private set

    fun begin(row: NoteRow) {
        editor = Editor(row.note()).apply { begin() }
    }

    fun back() {
        if (writing) return
        error = false
        if (editor != null) editor = null else selected = null
    }

    fun save() {
        if (writing) return
        val row = editor?.snapshot()?.row() ?: return
        writing = true
        error = false
        viewModelScope.launch {
            try {
                check(notes.update(row.id, row.title, row.tags) == 1)
                editor = null
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (_: Exception) {
                error = true
            } finally {
                writing = false
            }
        }
    }

    override fun onCleared() {
        db.close()
    }
}
