// JunyoungJung · 2026-12-17
package org.androidatlas.books

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.net.URLDecoder
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchTest {
    private fun request(body: String, status: Int = 200): Outcome {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/books") { exchange ->
            exchange.use {
                val query = URLDecoder.decode(it.requestURI.rawQuery, "UTF-8")
                val bytes = body.toByteArray()
                it.sendResponseHeaders(if (query == "q=한글 & 책&id=7") status else 400, bytes.size.toLong())
                it.responseBody.write(bytes)
            }
        }
        server.start()
        return try {
            val api = catalog("http://127.0.0.1:${server.address.port}/")
            runBlocking { search(api, "한글 & 책", 7) }
        } finally {
            server.stop(0)
        }
    }

    @Test fun readsTheTitlesInServerOrder() {
        val result = request("""{"books":[{"title":"첫 권"},{"title":"둘째 권"}]}""")
        assertEquals(Outcome.Found(listOf("첫 권", "둘째 권")), result)
    }

    @Test fun serverErrorIsNotAnEmptyShelf() {
        assertEquals(Outcome.Http(503), request("""{"message":"점검 중"}""", 503))
    }

    @Test fun onlyAnExplicitEmptyArrayMeansNoResults() {
        assertEquals(Outcome.Empty, request("""{"books":[]}"""))
    }

    @Test fun invalidBookIsNotAnEmptyShelf() {
        for (body in listOf("{}", """{"books":[null]}""", """{"books":[{}]}""", "not-json")) {
            assertEquals(Outcome.Invalid, request(body))
        }
    }

    @Test fun disconnectedBeforeHeaders() {
        val api = object : Catalog {
            override suspend fun get(query: String, id: Int): retrofit2.Response<Page> {
                throw java.io.IOException("응답을 받지 못함")
            }
        }
        assertEquals(Outcome.Disconnected, runBlocking { search(api, "drop", 5) })
    }
}
