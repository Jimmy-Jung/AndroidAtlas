// JunyoungJung · 2026-12-17
package org.androidatlas.notes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(lightColorScheme(primary = Color(0xFF14655C))) {
                NotePad()
            }
        }
    }
}

@Composable
fun NotePad() {
    val editor = remember { Editor(sampleNote()) }
    var detail by remember { mutableStateOf(false) }
    val draft = editor.draft
    fun back() {
        if (draft != null) editor.cancel() else detail = false
    }
    BackHandler(enabled = detail) { back() }
    Surface(Modifier.fillMaxSize(), color = Color(0xFFF6F8F7)) {
        Column(
            Modifier.safeDrawingPadding().imePadding()
                .verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("산책 일지   /   01", color = MaterialTheme.colorScheme.primary)
            Text(
                when {
                    !detail -> "메모 목록"
                    draft == null -> "메모 상세"
                    else -> "메모 편집"
                },
                style = MaterialTheme.typography.headlineLarge
            )
            Summary(if (detail) "원본" else "12월 17일", editor.original)
            when {
                !detail -> Button({ detail = true }) { Text("상세 열기") }
                draft == null -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(editor::begin) { Text("편집") }
                    OutlinedButton(::back) { Text("목록") }
                }
                else -> DraftForm(draft, editor::rename, editor::addTag, editor::cancel)
            }
        }
    }
}

@Composable
private fun Summary(label: String, note: Note) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE0EFE8))
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(label, color = MaterialTheme.colorScheme.primary)
            Text(note.title, style = MaterialTheme.typography.titleLarge)
            Text(note.tags.joinToString("  ") { "#$it" })
        }
    }
}

@Composable
private fun DraftForm(
    draft: Note,
    onRename: (String) -> Unit,
    onTag: (String) -> Unit,
    onCancel: () -> Unit
) {
    OutlinedTextField(
        value = draft.title,
        onValueChange = onRename,
        label = { Text("초안 제목") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
    Text("초안 태그    " + draft.tags.joinToString("  ") { "#$it" })
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton({ onRename("겨울 산책") }) { Text("겨울 산책") }
        OutlinedButton({ onTag("눈") }, enabled = "눈" !in draft.tags) { Text("눈 추가") }
    }
    Button(onCancel) { Text("취소") }
}
