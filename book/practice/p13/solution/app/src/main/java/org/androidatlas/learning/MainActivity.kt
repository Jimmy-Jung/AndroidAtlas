// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

// 화면이 다시 만들어져도 같은 프로세스에서 파일 작업은 한 번에 하나씩 수행한다.
private val fileLock = Any()

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val catalog = Catalog(FileStore(filesDir), ::sampleLectures)
        val notes = NoteDatabase.open(applicationContext).notes()
        val questions = QuestionFile(filesDir)
        setContent {
            MaterialTheme(lightColorScheme(primary = Color(0xff006859))) {
                Surface(Modifier.fillMaxSize()) { StudyRoom(catalog, notes, questions) }
            }
        }
    }
}

@Composable
private fun StudyRoom(catalog: Catalog, notes: NoteStore, questions: QuestionStore) {
    val desk = remember(questions) { QuestionDesk(questions) }
    var target by remember { mutableStateOf<Note?>(null) }
    var online by remember { mutableStateOf(false) }
    var shelf by remember { mutableStateOf(Shelf()) }
    var message by remember { mutableStateOf("저장 목록을 읽는 중입니다.") }
    var busy by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    suspend fun update(success: String, operation: () -> Shelf): Boolean {
        busy = true
        try {
            shelf = withContext(Dispatchers.IO) { synchronized(fileLock) { operation() } }
            message = success
            return true
        } catch (_: IOException) {
            message = "파일을 확인한 뒤 다시 시도하세요."
            return false
        } finally {
            busy = false
        }
    }

    fun select(id: String) {
        if (busy || shelf.lectures.none { it.id == id }) return
        scope.launch {
            update("강의 $id 선택") { catalog.select(id) }
        }
    }

    ReceiveQuestions(shelf.selectedId, desk)
    LaunchedEffect(catalog) {
        update("저장 목록을 확인했습니다.") { catalog.refresh(false) }
    }
    Column(
        Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("내 강의", style = MaterialTheme.typography.headlineMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (online) "온라인" else "오프라인", Modifier.weight(1f))
            Switch(online, { online = it }, enabled = !busy)
            Spacer(Modifier.width(12.dp))
            Button(enabled = !busy, onClick = {
                scope.launch {
                    update(if (online) "동기화 완료" else "저장 목록을 다시 읽었습니다.") {
                        catalog.refresh(online)
                    }
                }
            }) { Text("새로고침") }
        }
        Text(message, style = MaterialTheme.typography.bodyMedium)
        if (!busy && shelf.lectures.isEmpty()) {
            Text("저장된 강의가 없습니다.", style = MaterialTheme.typography.titleLarge)
            Text("온라인으로 전환하고 새로고침을 누르세요.")
        }
        shelf.lectures.forEach { lecture ->
            val selected = shelf.selectedId == lecture.id
            OutlinedButton(
                enabled = !busy,
                onClick = { select(lecture.id) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (selected) Color(0xffc8f5e5) else Color.Transparent,
                ),
            ) {
                Text("ID ${lecture.id}  ·  ${lecture.title}", Modifier.weight(1f))
                if (selected) Text("선택됨")
            }
        }
        shelf.detail?.let { lecture ->
            HorizontalDivider()
            key(lecture.id) {
                Classroom(lecture, notes, desk, ::select, target, onArrived = { target = null }) { note ->
                    if (!busy && shelf.lectures.any { it.id == note.lectureId }) {
                        scope.launch {
                            val opened = update("북마크로 이동했습니다.") {
                                catalog.select(note.lectureId)
                            }
                            if (opened) target = note
                        }
                    }
                }
            }
        }
    }
}
