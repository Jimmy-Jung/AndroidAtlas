// 정준영 · 2026-12-21
package org.androidatlas.frame

import android.content.ContentProvider
import android.content.ContentValues
import android.database.MatrixCursor
import android.net.Uri

class CardProvider : ContentProvider() {
    private val card = Uri.parse("content://org.androidatlas.frame.cards/card/7")

    override fun onCreate() = true
    override fun getType(uri: Uri) = null

    override fun query(
        uri: Uri, projection: Array<out String>?, selection: String?,
        selectionArgs: Array<out String>?, sortOrder: String?
    ): MatrixCursor {
        require(uri == card && projection?.toList() == listOf("title") &&
            selection == null && selectionArgs == null && sortOrder == null)
        val note = "PRIVATE_NOTE_ATLAS_714"
        context!!.getSharedPreferences("draft", 0).edit().putString("note", note).apply()
        return MatrixCursor(arrayOf("title")).apply { addRow(arrayOf("파도")) }
    }

    override fun insert(uri: Uri, values: ContentValues?) = throw UnsupportedOperationException()
    override fun update(uri: Uri, values: ContentValues?, selection: String?,
                        selectionArgs: Array<out String>?) = throw UnsupportedOperationException()
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?) =
        throw UnsupportedOperationException()
}
