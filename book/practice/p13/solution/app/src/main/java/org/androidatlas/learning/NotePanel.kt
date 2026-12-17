// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun NotePanel(id: String, player: LecturePlayer, store: NoteStore, review: (Note) -> Unit) {
    val loaded by remember(store) { store.observe() }.collectAsState(initial = null)
    val rows = loaded ?: return
    var editing by remember { mutableStateOf<Note?>(null) }
    val mine = rows.filter { it.lectureId == id }
    HorizontalDivider()
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = {
            player.pauseAt()
            editing = rows.openNote(id, player.video.currentPosition)
        }) { Text("필기하기") }
        ReviewList(rows, review)
    }
    if (mine.isEmpty()) Text("$id  ·  저장한 필기가 없습니다.")
    for (note in mine) {
        OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = {
            player.pauseAt(note.positionMs)
            editing = note
        }) {
            Text("${note.positionMs} ms  ·  ${note.memo}  ·  ${decode(note.ink).size}획")
            if (note.bookmarked) Text("  ★")
        }
    }
    editing?.let { NoteEditor(it, store) { editing = null } }
}

@Composable
private fun ReviewList(rows: List<Note>, review: (Note) -> Unit) {
    var visible by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { visible = true }) { Text("복습 목록") }
    if (!visible) return
    AlertDialog(
        onDismissRequest = { visible = false },
        title = { Text("모든 강의의 북마크") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                val bookmarks = rows.reviewList()
                if (bookmarks.isEmpty()) Text("북마크가 없습니다.")
                for (note in bookmarks) {
                    TextButton(onClick = {
                        visible = false
                        review(note)
                    }) { Text("${note.lectureId}  ·  ${note.positionMs} ms  ·  ${note.memo}") }
                }
            }
        },
        confirmButton = { TextButton(onClick = { visible = false }) { Text("닫기") } },
    )
}
