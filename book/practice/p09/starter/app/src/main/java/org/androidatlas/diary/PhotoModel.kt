// JunyoungJung · 2026-12-17
package org.androidatlas.diary

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PhotoModel(app: Application) : AndroidViewModel(app) {
    private val resolver = app.contentResolver
    var diary by mutableStateOf(Diary<Bitmap>())
        private set
    var busy by mutableStateOf(false)
        private set

    fun pick(uri: String?) {
        viewModelScope.launch {
            busy = true
            val current = diary
            diary = withContext(Dispatchers.IO) {
                current.pick(uri) { readPhoto(resolver, it) }
            }
            busy = false
        }
    }
}
