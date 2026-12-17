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

    private val opening = viewModelScope.launch {
        diary = withContext(Dispatchers.IO) {
            restore {
                if (file.exists()) readPhoto(resolver, Uri.fromFile(file).toString()) else null
            }
        }
        busy = false
    }

    fun pick(uri: String?) {
        viewModelScope.launch {
            opening.join()
            busy = true
            val current = diary
            diary = withContext(Dispatchers.IO) {
                current.pick(uri) { readPhoto(resolver, it).also(::save) }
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
