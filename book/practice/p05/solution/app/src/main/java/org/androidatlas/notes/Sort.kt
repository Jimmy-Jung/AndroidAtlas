// JunyoungJung · 2026-12-17
package org.androidatlas.notes

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.settings by preferencesDataStore(name = "walk")
private val titleOrder = booleanPreferencesKey("by_title")

class Sort(context: Context) {
    private val store = context.settings
    val byTitle = store.data.map { it[titleOrder] ?: false }

    suspend fun toggle() {
        store.edit { it[titleOrder] = !(it[titleOrder] ?: false) }
    }
}
