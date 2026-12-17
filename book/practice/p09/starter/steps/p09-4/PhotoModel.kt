// JunyoungJung · 2026-12-17
package org.androidatlas.diary

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

class PhotoModel(app: Application) : AndroidViewModel(app) {
    private val resolver = app.contentResolver
    private val file by lazy { File(app.noBackupFilesDir, "diary.png") }
    var diary by mutableStateOf(Diary<Bitmap>())
        private set
    var busy by mutableStateOf(true)
        private set

    var ink by mutableStateOf(Ink())
        private set

    private val opening = viewModelScope.launch {
        diary = withContext(Dispatchers.IO) {
            restore {
                if (file.exists()) readPhoto(resolver, Uri.fromFile(file).toString()) else null
            }
        }
        if (diary.photo != null) loadInk()
        busy = false
    }

    private suspend fun loadInk() {
        ink = try {
            withContext(Dispatchers.IO) { InkFile(file).read() }
        } catch (_: IOException) {
            diary = diary.copy(message = "획을 읽을 수 없습니다. 새로 그리면 덮어씁니다.")
            Ink()
        }
    }

    fun change(next: Ink) {
        if (busy || diary.photo == null) return
        busy = true
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { InkFile(file).save(next) }
                ink = next
                diary = diary.copy(message = "획을 저장했습니다.")
            } catch (_: IOException) {
                diary = diary.copy(message = "획 저장 실패. 저장 공간을 확인하고 다시 시도하세요.")
            } finally {
                busy = false
            }
        }
    }

    fun pick(uri: String?) {
        viewModelScope.launch {
            opening.join()
            busy = true
            val current = diary
            diary = withContext(Dispatchers.IO) {
                current.pick(uri) { readPhoto(resolver, it).also(::save) }
            }
            if (diary.photo !== current.photo) {
                ink = Ink()
                loadInk()
            }
            busy = false
        }
    }

    private fun save(photo: Bitmap) {
        val draft = File(file.parentFile, "draft.png")
        try {
            draft.outputStream().use { output ->
                if (!photo.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                    throw IOException("PNG 기록 실패")
                }
                output.fd.sync()
            }
            if (!draft.renameTo(file)) throw IOException("사진 교체 실패")
        } finally {
            draft.delete()
        }
    }
}
