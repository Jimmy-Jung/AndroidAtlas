// JunyoungJung · 2026-12-17
package org.androidatlas.diary

import java.io.IOException

fun <T> restore(read: () -> T?): Diary<T> = try {
    read()?.let { Diary(it, "보관한 사진을 열었습니다.") } ?: Diary()
} catch (_: IOException) {
    Diary(message = "보관한 사진을 읽을 수 없습니다. 파일이 손상됐을 수 있습니다. 다시 선택하세요.")
} catch (_: SecurityException) {
    Diary(message = "보관한 사진에 접근할 권한이 없습니다. 다시 선택하세요.")
}
