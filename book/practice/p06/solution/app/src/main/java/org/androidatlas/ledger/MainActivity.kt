// JunyoungJung · 2026-12-17
package org.androidatlas.ledger

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val ledger: Ledger by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(lightColorScheme(primary = Color(0xff00685c))) {
                LedgerScreen(ledger)
            }
        }
    }
}

class Ledger(app: Application) : AndroidViewModel(app) {
    val dao = LedgerDb.get(app).expenses()
    var day by mutableStateOf(LocalDate.of(2026, 12, 30))
    var draft by mutableStateOf("")
    var message by mutableStateOf("")
    var busy by mutableStateOf(false)

    fun submit() {
        if (busy) return
        busy = true
        viewModelScope.launch {
            try {
                if (saveExpense(day.toString(), draft, dao::insert)) {
                    draft = ""
                    message = "저장했습니다"
                } else {
                    message = "1원 이상을 숫자만 써서 입력하세요"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message = "저장 실패 · 입력을 확인하고 다시 시도하세요"
            } finally {
                busy = false
            }
        }
    }
}

fun money(value: Number) = String.format(Locale.KOREA, "%,d원", value)

@Composable
fun LedgerScreen(ledger: Ledger) {
    val focus = LocalFocusManager.current
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("지출 기록", style = MaterialTheme.typography.headlineMedium)
        Text("거래일  ${ledger.day}")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("2026-12-30", "2026-12-31", "2027-01-01").forEach {
                val date = LocalDate.parse(it)
                FilterChip(
                    selected = date == ledger.day,
                    onClick = { ledger.day = date; ledger.message = "" },
                    enabled = !ledger.busy,
                    label = { Text("${date.monthValue}월 ${date.dayOfMonth}일") }
                )
            }
        }
        OutlinedTextField(
            value = ledger.draft,
            onValueChange = { ledger.draft = it; ledger.message = "" },
            label = { Text("지출액 (원)") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !ledger.busy,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Button(
            onClick = { focus.clearFocus(); ledger.submit() },
            enabled = !ledger.busy,
            modifier = Modifier.fillMaxWidth()
        ) { Text("지출 저장") }
        if (ledger.message.isNotEmpty()) Text(ledger.message)
        HorizontalDivider()
        Receipts(ledger)
    }
}

@Composable
fun Receipts(ledger: Ledger) {
    val month = YearMonth.from(ledger.day)
    key(month) {
        val query = remember(ledger) {
            val range = bounds(month)
            ledger.dao.observe(range.start, range.until)
        }
        val rows by query.collectAsStateWithLifecycle(emptyList())
        Text("$month · ${rows.size}건")
        Text("월 합계  ${money(total(rows))}", style = MaterialTheme.typography.headlineSmall)
        rows.forEach { Receipt(it) }
    }
}

@Composable
fun Receipt(row: Expense) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("#${row.id}    ${row.day}")
        Text(money(row.won), style = MaterialTheme.typography.titleMedium)
    }
}
