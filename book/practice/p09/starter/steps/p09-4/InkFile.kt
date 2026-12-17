// JunyoungJung · 2026-12-17
package org.androidatlas.diary

import java.io.*
import java.security.MessageDigest

class InkFile(private val photo: File) {
    private val file = File(photo.parentFile, "diary.ink")

    private fun photoId() = MessageDigest.getInstance("SHA-256").digest(photo.readBytes())

    fun save(ink: Ink) {
        val draft = File(photo.parentFile, "draft.ink")
        try {
            draft.outputStream().use { stream ->
                val out = DataOutputStream(stream.buffered())
                out.write(photoId())
                out.writeInt(ink.strokes.size)
                for (line in ink.strokes) {
                    out.writeInt(line.size)
                    for (p in line) {
                        out.writeFloat(p.x)
                        out.writeFloat(p.y)
                    }
                }
                out.flush()
                stream.fd.sync()
            }
            if (!draft.renameTo(file)) throw IOException("획 교체 실패")
        } finally {
            draft.delete()
        }
    }

    fun read(): Ink {
        if (!file.exists()) return Ink()
        val input = DataInputStream(file.readBytes().inputStream())
        val id = ByteArray(32)
        input.readFully(id)
        if (!id.contentEquals(photoId())) return Ink()
        val count = input.readInt()
        if (count !in 0..input.available() / 20) throw IOException("획 개수 오류")
        val lines = List(count) {
            val n = input.readInt()
            if (n !in 2..input.available() / 8) throw IOException("점 개수 오류")
            List(n) { Point(input.readFloat(), input.readFloat()) }
        }
        return Ink(lines)
    }
}
