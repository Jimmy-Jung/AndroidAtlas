// JunyoungJung · 2026-12-17
package org.androidatlas.notes

fun visible(all: List<NoteRow>, byTitle: Boolean, query: String): List<NoteRow> {
    val matches = all.filter { it.title.contains(query.trim(), ignoreCase = true) }
    return if (byTitle) matches.sortedWith(compareBy({ it.title }, { it.id })) else matches
}
