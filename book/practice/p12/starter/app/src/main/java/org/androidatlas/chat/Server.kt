// JunyoungJung · 2026-12-17
package org.androidatlas.chat

import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONException
import org.json.JSONObject

object Server {
    private const val base = "http://10.0.2.2:18042/turns"
    private val http = OkHttpClient()

    private suspend fun post(url: String, body: String) = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(url)
            .post(body.toRequestBody("application/json".toMediaType())).build()
        http.newCall(request).execute().use {
            if (!it.isSuccessful) throw IOException("HTTP ${it.code}")
            it.body!!.string()
        }
    }

    suspend fun submit(turn: Long, question: String) {
        val body = JSONObject().put("attempt_id", turn).put("question", question)
        post(base, body.toString())
    }

    suspend fun confirm(answer: Answer, action: String, state: String) {
        val body = post("$base/${answer.turn}/$action?seq=${answer.seq}", "")
        val receipt = JSONObject(body)
        if (receipt.getString("state") != state || receipt.getInt("seq") != answer.seq ||
            receipt.getString("text") != answer.text) throw IOException("수신 기록 불일치")
    }

    fun events(turn: Long, after: Int, gap: Boolean, lateFrom: Long? = null) = callbackFlow {
        val late = if (after == 0 && lateFrom != null) "&late_from=$lateFrom" else ""
        val url = "$base/$turn/events?after=$after&gap=$gap$late"
        val call = http.newCall(Request.Builder().url(url).build())
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) { close(e) }

            override fun onResponse(call: Call, response: Response) {
                try {
                    response.use {
                        if (!it.isSuccessful) throw IOException("HTTP ${it.code}")
                        val source = it.body!!.source()
                        while (true) {
                            val json = JSONObject(source.readUtf8LineStrict())
                            val type = json.getString("type")
                            val text = when (type) {
                                "delta" -> json.getString("text")
                                "progress" -> json.getString("tool")
                                "done" -> ""
                                else -> throw IOException("알 수 없는 사건")
                            }
                            val event = Event(json.getLong("turn"), json.getInt("seq"), type, text)
                            if (trySendBlocking(event).isFailure || type == "done") break
                        }
                    }
                    close()
                } catch (error: IOException) {
                    close(error)
                } catch (error: JSONException) {
                    close(error)
                }
            }
        })
        awaitClose { call.cancel() }
    }
}
