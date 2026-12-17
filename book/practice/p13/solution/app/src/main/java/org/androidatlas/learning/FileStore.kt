// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import android.util.AtomicFile
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import org.json.JSONException
import org.json.JSONArray
import org.json.JSONObject

class FileStore(directory: File) : LectureStore {
    private val file = AtomicFile(File(directory, "lectures.json"))

    override fun read(): Shelf {
        val text = try {
            file.readFully().decodeToString()
        } catch (_: FileNotFoundException) {
            return Shelf()
        }
        return try {
            decode(JSONObject(text))
        } catch (error: JSONException) {
            throw IOException("강의 파일 형식 오류", error)
        }
    }

    private fun decode(data: JSONObject): Shelf {
        val rows = data.getJSONArray("lectures")
        val lectures = List(rows.length()) { index ->
            val row = rows.getJSONObject(index)
            Lecture(row.getString("id"), row.getString("title"))
        }
        return Shelf(lectures, data.optString("selectedId").ifEmpty { null })
    }

    override fun write(shelf: Shelf) {
        val rows = JSONArray()
        for (lecture in shelf.lectures) {
            rows.put(JSONObject().put("id", lecture.id).put("title", lecture.title))
        }
        val data = JSONObject().put("lectures", rows).put("selectedId", shelf.selectedId)
        val output = file.startWrite()
        try {
            output.write(data.toString().encodeToByteArray())
            file.finishWrite(output)
        } catch (failure: Exception) {
            file.failWrite(output)
            throw failure
        }
    }
}
