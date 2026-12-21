// 정준영 · 2026-12-21
import java.io.IOException

private fun firstKey(input: List<Number>) = input.first()
private fun writeKey(output: MutableList<in Int>) = output.add(3)
private inline fun <reified T> countKeys(values: List<*>) = values.count { it is T }

private class Replay(private val keys: List<Int>) {
    val first by lazy {
        println("read first")
        firstKey(keys)
    }
}

private fun show(text: String?) {
    println("received=" + (text ?: "empty"))
}

private fun inspect(keys: List<Int>): String {
    val log = KeyLog(keys)
    val result = try {
        log.use { source ->
            var value = "not called"
            source.visit { text ->
                show(text)
                value = text ?: "empty"
            }
            value
        }
    } catch (e: IOException) {
        "error=" + e.message
    }
    println("$result closed=${log.isClosed}")
    check(log.isClosed)
    return result
}

private data class Key(val digit: Int)

// null을 반환한 같은 Java 메서드를 non-null 타입으로 받을 때의 대조군입니다.
private fun requireText() {
    val log = KeyLog(emptyList())
    try {
        log.use { source ->
            val text: String = source.read()
            error("unexpected text: $text")
        }
    } catch (e: NullPointerException) {
        check(log.isClosed)
        println("required=${e.javaClass.simpleName} closed=${log.isClosed}")
    }
}

fun main() {
    val keys = mutableListOf(1, 2)
    val replay = Replay(keys)
    println("before first access")
    println("first=${replay.first}, again=${replay.first}")
    check(firstKey(keys) == KeyLog.first(keys))
    val output = mutableListOf<Number>()
    KeyLog.replay(keys, output)
    writeKey(output)
    check(output == listOf(1, 2, 3))
    println("source=$keys output=$output")
    val mixed: List<Any> = keys + "3"
    check(countKeys<Int>(mixed) == 2)
    println("integers=${countKeys<Int>(mixed)}")
    check(inspect(keys) == "[1, 2]")
    check(inspect(emptyList()) == "empty")
    check(inspect(listOf(-1)) == "error=broken")
    requireText()
    val a = Key(1)
    val b = Key(1)
    val found = b in hashSetOf(a)
    println("same=${a === b} equal=${a == b} found=$found")
    check(a !== b && a == b && a.hashCode() == b.hashCode() && found)
}
