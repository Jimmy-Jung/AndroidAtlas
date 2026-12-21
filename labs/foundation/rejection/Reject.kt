// 정준영 · 2026-12-21
// 이 파일은 실패하는 줄을 확인하기 위한 별도 컴파일 입력입니다.
private fun addFraction(output: MutableList<Number>) = output.add(0.5)
private fun rejected(keys: MutableList<Int>, mixed: List<Any>) {
    addFraction(keys)
    KeyLog.replay(keys, mutableListOf<String>())
    val log = KeyLog(keys)
    println(log.keys)
    println(mixed is List<Int>)
}
