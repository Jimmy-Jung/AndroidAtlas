// JunyoungJung · 2026-12-17
package org.androidatlas.length

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class LengthUnit(val symbol: String, val power: Int) {
    CM("cm", -2), M("m", 0)
}

data class Readout(val text: String, val isError: Boolean = false)

private val ink = Color(0xFF143637)
private val teal = Color(0xFF00675F)
private val mint = Color(0xFFD5F1E9)
private val paper = Color(0xFFF6F8F5)

@Composable
fun LengthPage(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(paper).safeDrawingPadding()) {
        Column(
            Modifier.align(Alignment.Center).widthIn(max = 560.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("길이 변환기", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = ink)
                Spacer(Modifier.weight(1f))
                Text("LengthLab", color = teal, fontWeight = FontWeight.SemiBold)
            }
            Canvas(Modifier.fillMaxWidth().height(18.dp)) {
                for (mark in 0..40) {
                    val x = size.width * mark / 40
                    val height = if (mark % 5 == 0) size.height else size.height * .42f
                    drawLine(teal, Offset(x, 0f), Offset(x, height), 1.dp.toPx())
                }
            }
            content()
        }
    }
}

@Composable
fun LengthField(raw: String, onChange: (String) -> Unit) {
    val focus = LocalFocusManager.current
    OutlinedTextField(
        value = raw,
        onValueChange = onChange,
        singleLine = true,
        label = { Text("길이 입력") },
        textStyle = MaterialTheme.typography.headlineSmall.copy(color = ink),
        trailingIcon = {
            TextButton(onClick = { onChange("") }) { Text("지우기", color = teal) }
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = teal, focusedLabelColor = teal,
            unfocusedContainerColor = Color.White, focusedContainerColor = Color.White
        )
    )
    Text("예시를 누르거나 직접 입력하세요", color = ink, fontSize = 14.sp)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (sample in listOf("100", "0", "공백", "abc", "0.05")) {
            TextButton(
                onClick = {
                    focus.clearFocus()
                    onChange(if (sample == "공백") "   " else sample)
                },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                contentPadding = PaddingValues(2.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.textButtonColors(containerColor = Color.White, contentColor = teal)
            ) { Text(sample) }
        }
    }
}

@Composable
fun UnitRow(label: String, selected: LengthUnit, onPick: (LengthUnit) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, color = ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(86.dp))
        for (unit in LengthUnit.entries) {
            FilterChip(
                selected = unit == selected,
                onClick = { onPick(unit) },
                label = { Text(unit.symbol, fontSize = 17.sp) },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.White, labelColor = ink,
                    selectedContainerColor = teal, selectedLabelColor = Color.White
                )
            )
        }
    }
}

@Composable
fun Answer(title: String, result: Readout) {
    val foreground = if (result.isError) Color(0xFF8F3016) else ink
    val background = if (result.isError) Color(0xFFFFE8DB) else mint
    Column(
        Modifier.fillMaxWidth().background(background, RoundedCornerShape(18.dp))
            .semantics { liveRegion = LiveRegionMode.Polite }.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(if (result.isError) "입력 확인" else title, color = foreground, fontSize = 15.sp)
        Text(result.text, fontWeight = FontWeight.Bold, color = foreground,
            fontSize = if (result.isError || result.text.length > 12) 19.sp else 32.sp,
            lineHeight = if (result.isError || result.text.length > 12) 28.sp else 40.sp)
    }
}
