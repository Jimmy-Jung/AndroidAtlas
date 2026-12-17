// JunyoungJung · 2026-12-17
package org.androidatlas.notes

import androidx.compose.runtime.*

data class Note(val id: Long, val title: String, val tags: MutableList<String>)

fun sampleNote() = Note(1L, "아침 산책", mutableStateListOf("강변"))

class Editor(val original: Note) {
    var draft by mutableStateOf<Note?>(null)
        private set

    fun begin() {
        draft = original.copy(tags = original.tags.toMutableStateList())
    }

    fun rename(title: String) {
        draft = draft?.copy(title = title)
    }

    fun addTag(tag: String) {
        val tags = draft?.tags ?: return
        if (tag.isNotBlank() && tag !in tags) tags.add(tag)
    }

    fun cancel() {
        draft = null
    }
}

fun Editor.snapshot(): Note? = draft?.let { it.copy(tags = it.tags.toMutableList()) }
