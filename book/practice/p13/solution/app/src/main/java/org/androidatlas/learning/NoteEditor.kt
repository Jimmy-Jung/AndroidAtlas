// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import android.database.sqlite.SQLiteException
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun NoteEditor(initial: Note, store: NoteStore, close: () -> Unit) {
    var draft by remember { mutableStateOf(initial) }
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = { if (!saving) close() },
        title = { Text("${draft.lectureId}  ·  ${draft.positionMs} ms") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    draft.memo, { draft = draft.copy(memo = it) },
                    label = { Text("메모") }, singleLine = true, enabled = !saving,
                )
                Spacer(Modifier.height(12.dp))
                Drawing(draft.ink, !saving) { draft = draft.copy(ink = it) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${decode(draft.ink).size}획", Modifier.weight(1f))
                    TextButton(
                        onClick = { draft = draft.undo() },
                        enabled = !saving && draft.ink.isNotEmpty(),
                    ) { Text("한 획 취소") }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(draft.bookmarked, { draft = draft.copy(bookmarked = it) }, enabled = !saving)
                    Text("북마크")
                }
                if (failed) Text("저장 공간을 확인한 뒤 다시 저장하세요.")
            }
        },
        dismissButton = { TextButton(enabled = !saving, onClick = close) { Text("닫기") } },
        confirmButton = {
            Button(enabled = !saving, onClick = {
                saving = true
                scope.launch {
                    try {
                        store.save(draft)
                        close()
                    } catch (_: SQLiteException) {
                        failed = true
                        saving = false
                    }
                }
            }) { Text("저장") }
        },
    )
}

@Composable
private fun Drawing(ink: String, enabled: Boolean, change: (String) -> Unit) {
    val lines by rememberUpdatedState(remember(ink) { decode(ink) })
    var current by remember { mutableStateOf(emptyList<Dot>()) }
    Canvas(
        Modifier.fillMaxWidth().aspectRatio(2f).background(Color.White).clipToBounds()
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                fun Offset.dot() = Dot(
                    (x / size.width).coerceIn(0f, 1f),
                    (y / size.height).coerceIn(0f, 1f),
                )
                detectDragGestures(
                    onDragStart = { current = listOf(it.dot()) },
                    onDrag = { event, _ -> current = current + event.position.dot() },
                    onDragEnd = {
                        change(encode(lines + listOf(current)))
                        current = emptyList()
                    },
                    onDragCancel = { current = emptyList() },
                )
            }
    ) {
        fun Dot.offset() = Offset(x * size.width, y * size.height)
        for (line in lines + listOf(current)) {
            line.zipWithNext { from, to ->
                drawLine(Color(0xff006859), from.offset(), to.offset(), 4.dp.toPx(), StrokeCap.Round)
            }
        }
    }
}
