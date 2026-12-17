// JunyoungJung · 2026-12-17
package org.androidatlas.diary

import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    private val model by viewModels<PhotoModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
                model.pick(uri?.toString())
            }
            MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF006D70))) {
                var comparing by remember { mutableStateOf(false) }
                if (comparing) {
                    BackHandler { comparing = false }
                    Comparison { comparing = false }
                } else DiaryEditor(model.diary, model.busy, model.ink, model::change, {
                    comparing = true
                }) {
                    picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                }
            }
        }
    }
}

@Composable
fun DiaryEditor(
    diary: Diary<Bitmap>, busy: Boolean, ink: Ink, change: (Ink) -> Unit,
    compare: () -> Unit, choose: () -> Unit,
) {
    val photo = diary.photo
    Column(
        Modifier.fillMaxSize().background(Color(0xFFFFFBF2)).safeDrawingPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("사진 일기", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
            TextButton(onClick = compare) { Text("획 비교") }
            OutlinedButton(onClick = choose, enabled = !busy) {
                Text(if (diary == Diary<Bitmap>()) "사진 선택" else "다시 선택")
            }
        }
        Text(if (busy) "처리 중입니다." else diary.message)
        Box(
            Modifier.fillMaxWidth().weight(1f).background(Color(0xFFE6EFEB)),
            contentAlignment = Alignment.Center,
        ) {
            if (photo == null) Text("비어 있는 사진 칸")
            else Drawing(photo, ink, !busy) { change(ink.add(it)) }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val count = ink.strokes.size
            val mark = listOf(sunMark, sailMark).getOrNull(count)
            Text("${count}획")
            Button(
                { mark?.let { change(ink.add(it)) } }, Modifier.weight(1f),
                enabled = !busy && mark != null && photo?.width == 1080 && photo.height == 720,
            ) { Text("기준 획") }
            Button(
                { change(ink.undo()) }, Modifier.weight(1f), enabled = !busy && count > 0,
            ) { Text("되돌리기") }
        }
    }
}
