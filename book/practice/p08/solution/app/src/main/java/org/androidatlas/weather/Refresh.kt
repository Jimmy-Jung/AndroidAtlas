// JunyoungJung · 2026-12-17
package org.androidatlas.weather

import android.content.Context
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.work.*
import java.util.concurrent.TimeUnit

fun workName(city: City) = "weather-${city.name}"

class RefreshWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val city = City.entries.find { it.name == inputData.getString("city") }
            ?: return Result.failure()
        val cache = WeatherCache(applicationContext.weatherData)
        return if (cache.refresh(city)) Result.success() else Result.retry()
    }
}

fun schedule(manager: WorkManager, city: City) {
    val request = OneTimeWorkRequestBuilder<RefreshWorker>()
        .setInputData(workDataOf("city" to city.name))
        .setInitialDelay(10, TimeUnit.SECONDS)
        .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
        .setBackoffCriteria(BackoffPolicy.LINEAR, 10, TimeUnit.SECONDS)
        .build()
    manager.enqueueUniqueWork(workName(city), ExistingWorkPolicy.KEEP, request)
}

@Composable
fun Reservations(city: City) {
    val manager = WorkManager.getInstance(LocalContext.current)
    var taps by remember(city) { mutableIntStateOf(0) }
    Button(onClick = {
        schedule(manager, city)
        taps++
    }) {
        Text("${city.label} 갱신 예약 · ${taps}회 누름")
    }
    Text("10초 이후 연결 시 실행 · 미완료 작업")
    for (target in City.entries) {
        val flow = remember(target) { manager.getWorkInfosForUniqueWorkFlow(workName(target)) }
        val history by flow.collectAsState(initial = null)
        val pending = history?.filterNot { it.state.isFinished }
        val count = pending?.size ?: "…"
        val retry = if (pending?.any { it.runAttemptCount > 0 } == true) " · 재시도 중" else ""
        Text("${target.label}  ${count}건$retry")
    }
}
