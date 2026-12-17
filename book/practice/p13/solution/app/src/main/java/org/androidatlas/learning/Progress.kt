// JunyoungJung · 2026-12-17
package org.androidatlas.learning

class Progress(
    private val lectureId: String,
    private val read: (String) -> Long?,
    private val write: (String, Long) -> Unit,
) {
    val savedMs: Long? get() = read(lectureId)

    fun save(positionMs: Long) {
        write(lectureId, positionMs)
    }
}
