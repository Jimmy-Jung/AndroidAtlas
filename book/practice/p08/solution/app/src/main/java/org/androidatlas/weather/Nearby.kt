// JunyoungJung · 2026-12-17
package org.androidatlas.weather

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*

fun onPermission(granted: Boolean, choose: (City) -> Unit) {
    if (granted) choose(City.SEOUL)
}

@Composable
fun Nearby(choose: (City) -> Unit) {
    var notice by remember { mutableStateOf("") }
    val request = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notice = if (granted) "위치 허용 · 실습 위치는 서울입니다."
                 else "위치 미허용 · 도시를 직접 선택하세요."
        onPermission(granted, choose)
    }

    Text("위치 권한 실습 · 실제 위치는 읽지 않습니다.")
    OutlinedButton(onClick = {
        request.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
    }) {
        Text("위치로 선택")
    }
    if (notice.isNotEmpty()) Text(notice)
}
