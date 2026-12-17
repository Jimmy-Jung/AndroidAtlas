// JunyoungJung · 2026-12-17
package org.androidatlas.notes

import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    private val book by viewModels<Notebook>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(lightColorScheme(primary = Color(0xFF14655C))) {
                NotePad(book)
            }
        }
    }
}

@Composable
fun NotePad(book: Notebook) {
    val rows by book.rows.collectAsStateWithLifecycle(emptyList())
    var query by rememberSaveable { mutableStateOf("") }
    val selected = rows.find { it.id == book.selected }
    val editor = book.editor
    BackHandler(enabled = book.selected != null) { book.back() }
    Surface(Modifier.fillMaxSize(), color = Color(0xFFF6F8F7)) {
        Column(
            Modifier.safeDrawingPadding().imePadding()
                .verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("산책 일지   /   DB 2", color = MaterialTheme.colorScheme.primary)
            when {
                selected == null -> {
                    Text("메모 목록", style = MaterialTheme.typography.headlineLarge)
                    val byTitle by book.byTitle.collectAsStateWithLifecycle(false)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(if (byTitle) "현재 제목순" else "현재 번호순",
                            Modifier.align(androidx.compose.ui.Alignment.CenterVertically))
                        OutlinedButton(book::toggleOrder) {
                            Text(if (byTitle) "번호순" else "제목순")
                        }
                    }
                    OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(),
                        label = { Text("제목 검색") }, singleLine = true)
                    val shown = visible(rows, byTitle, query)
                    if (query.isNotEmpty()) {
                        if (shown.isEmpty()) Text("검색 결과가 없습니다")
                        OutlinedButton({ query = "" }) { Text("전체 보기") }
                    }
                    shown.forEach { row ->
                        Summary("번호 ${row.id}   ·   저장 ${row.saves}회", row.note())
                        Button({ book.selected = row.id }) { Text("상세 열기") }
                    }
                }
                editor == null -> {
                    Text("메모 상세", style = MaterialTheme.typography.headlineLarge)
                    Summary("저장본", selected.note())
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button({ book.begin(selected) }) { Text("편집") }
                        OutlinedButton(book::back) { Text("목록") }
                    }
                }
                else -> {
                    Text("메모 편집", style = MaterialTheme.typography.headlineLarge)
                    Summary("저장본", selected.note())
                    if (book.writing) Text("저장 중…")
                    else {
                        if (book.error) Text("저장할 수 없습니다. 다시 시도하세요.")
                        editor.draft?.let {
                            DraftForm(it, editor::rename, editor::addTag, book::back, book::save)
                        }
                    }
                }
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
    onCancel: () -> Unit,
    onSave: () -> Unit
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
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onSave, enabled = draft.title.isNotBlank()) { Text("저장") }
        OutlinedButton(onCancel) { Text("취소") }
    }
}
