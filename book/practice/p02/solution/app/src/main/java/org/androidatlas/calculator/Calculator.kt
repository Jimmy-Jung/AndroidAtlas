// JunyoungJung · 2026-12-17
package org.androidatlas.calculator

const val ZERO_ERROR = "0으로 나눌 수 없어요"

fun press(display: String, key: String): String {
    if (key == "C") return "0"
    if (display == ZERO_ERROR) return display
    if (display.startsWith("= ")) return if (key in "0123456789") key else display

    val parts = display.split(" ")
    if (key == "=" && parts.size == 3) {
        val left = parts[0].toLongOrNull() ?: return display
        val right = parts[2].toLongOrNull() ?: return display
        val result = calculate(left, parts[1], right) ?: return ZERO_ERROR
        return "= $result"
    }
    if (key in listOf("+", "−", "×", "÷")) {
        return if (parts.size == 1) "$display $key" else display
    }
    if (key.length != 1 || key[0] !in '0'..'9') return display
    if (parts.size == 2) return "$display $key"
    if (parts.last().length >= 9) return display
    return if (parts.last() == "0") display.dropLast(1) + key else display + key
}

fun calculate(left: Long, operator: String, right: Long): Long? =
    when (operator) {
        "+" -> left + right
        "−" -> left - right
        "×" -> left * right
        "÷" -> if (right == 0L) null else left / right
        else -> null
    }
