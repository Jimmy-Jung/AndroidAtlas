// JunyoungJung · 2026-12-17
package org.androidatlas.diary

import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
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
                DiaryPage(model.diary, model.busy) {
                    picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                }
            }
        }
    }
}

@Composable
fun DiaryPage(diary: Diary<Bitmap>, busy: Boolean, choose: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Color(0xFFFFFBF2)).safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("사진 일기", style = MaterialTheme.typography.headlineLarge)
        Text(if (busy) "사진을 준비하고 있습니다." else diary.message)
        Box(
            Modifier.fillMaxWidth().weight(1f).background(Color(0xFFE6EFEB)),
            contentAlignment = Alignment.Center,
        ) {
            val photo = diary.photo
            if (photo == null) Text("비어 있는 사진 칸")
            else Image(photo.asImageBitmap(), "일기 사진", Modifier.fillMaxSize())
        }
        Button(onClick = choose, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
            Text(if (diary == Diary<Bitmap>()) "사진 선택" else "다시 선택")
        }
    }
}
