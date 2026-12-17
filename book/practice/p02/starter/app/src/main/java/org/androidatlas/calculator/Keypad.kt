// JunyoungJung · 2026-12-17
package org.androidatlas.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val rows = listOf("789÷", "456×", "123−", "C0=+")
private val ink = Color(0xFF143334)
private val accent = Color(0xFF116858)

@Composable
fun Keypad(display: String, onKey: (String) -> Unit) {
    MaterialTheme {
        BoxWithConstraints(
            Modifier.fillMaxSize().background(Color(0xFFF2F6F5)).safeDrawingPadding()
        ) {
            val wide = maxWidth > maxHeight
            val keyHeight = ((maxHeight - if (wide) 66.dp else 260.dp) / 4)
                .coerceIn(48.dp, 86.dp)
            @Composable fun readout(modifier: Modifier) {
                Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("KeyCalc   /   Compose", color = accent, fontWeight = FontWeight.Bold)
                    Text(display, color = ink, textAlign = TextAlign.End,
                        fontSize = if (display.length <= 9) 38.sp else 22.sp,
                        fontWeight = FontWeight.Medium, modifier = Modifier.fillMaxWidth())
                    Text("정수 계산기  ·  C로 초기화", color = Color(0xFF4C6564), fontSize = 14.sp)
                }
            }
            @Composable fun keys(modifier: Modifier) {
                Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { symbol ->
                                val key = symbol.toString()
                                val fill = when {
                                    key == "=" -> accent
                                    key == "C" -> Color(0xFFFFE3D7)
                                    symbol.isDigit() -> Color.White
                                    else -> Color(0xFFD0EAE3)
                                }
                                Button(
                                    onClick = { onKey(key) },
                                    modifier = Modifier.weight(1f).heightIn(min = keyHeight),
                                    shape = RoundedCornerShape(18.dp),
                                    contentPadding = PaddingValues(4.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = fill,
                                        contentColor = if (key == "=") Color.White else ink
                                    )
                                ) { Text(key, fontSize = 24.sp) }
                            }
                        }
                    }
                }
            }
            val panel = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp)
            if (wide) {
                Row(panel.align(Alignment.Center), horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    readout(Modifier.weight(1f))
                    keys(Modifier.weight(1.25f))
                }
            } else {
                Column(panel.align(Alignment.Center), verticalArrangement = Arrangement.spacedBy(32.dp)) {
                    readout(Modifier.fillMaxWidth())
                    keys(Modifier.fillMaxWidth())
                }
            }
        }
    }
}
