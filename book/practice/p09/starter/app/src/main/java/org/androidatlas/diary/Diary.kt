// JunyoungJung · 2026-12-17
package org.androidatlas.diary

import java.io.IOException

data class Diary<T>(
    val photo: T? = null,
    val message: String = "일기에 넣을 사진을 한 장 고르세요.",
) {
    fun pick(uri: String?, open: (String) -> T): Diary<T> {
        if (uri == null) return Diary(message = "선택을 취소했습니다.")
        return try {
            Diary(open(uri), "사진을 골랐습니다.")
        } catch (_: SecurityException) {
            copy(message = "사진을 읽을 권한이 없습니다. 다시 선택하세요.")
        } catch (_: IOException) {
            copy(message = "사진을 읽거나 저장할 수 없습니다. 파일과 저장 공간을 확인하세요.")
        }
    }
}
