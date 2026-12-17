// JunyoungJung · 2026-12-17
package org.androidatlas.weather

import android.os.Bundle
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(lightColorScheme(primary = Color(0xFF00675E))) {
                WeatherPage()
            }
        }
    }
}

@Composable
fun WeatherPage() {
    var selected by rememberSaveable { mutableStateOf<City?>(null) }
    val context = LocalContext.current.applicationContext
    val cache = remember(context) { WeatherCache(context.weatherData) }
    val snapshot by cache.state.collectAsState(initial = null)
    val scope = rememberCoroutineScope()
    Column(
        Modifier.fillMaxSize().safeDrawingPadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("도시 날씨", style = MaterialTheme.typography.headlineLarge)
        Text("가상 관측소  ·  한국 시각", color = MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            City.entries.forEach { city ->
                Button(onClick = { selected = city }, modifier = Modifier.weight(1f)) {
                    Text(city.label)
                }
            }
        }
        Nearby { selected = it }
        val state = snapshot
        if (state == null) {
            Text("저장본 읽는 중…")
            return@Column
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("오프라인 실험", Modifier.weight(1f))
            Switch(checked = state.offline, onCheckedChange = { enabled ->
                scope.launch { cache.setOffline(enabled) }
            })
        }
        val city = selected
        if (city == null) {
            Text("도시를 선택하세요.")
        } else {
            WeatherCard(city, state.readings[city], state.offline)
            Reservations(city)
            LaunchedEffect(city, state.offline) {
                if (!state.offline) delay(800)
                cache.refresh(city)
            }
        }
    }
}

@Composable
fun WeatherCard(city: City, reading: Observation?, offline: Boolean) {
    Surface(
        Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
        color = Color(0xFFE1F4F0), contentColor = Color(0xFF003B39)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("선택한 도시  ·  ${city.label}")
            if (reading == null) {
                Text(if (offline) "오프라인 · 저장본 없음" else "첫 관측 조회 중…")
            } else {
                Text("${reading.city.label}   ${reading.celsius}°C", style = MaterialTheme.typography.displaySmall)
                Text("관측  ${reading.observedAt}")
                Text(if (offline) "오프라인 · 마지막 저장본" else "온라인 · 마지막 저장본")
            }
        }
    }
}
