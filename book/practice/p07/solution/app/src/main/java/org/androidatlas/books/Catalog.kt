// JunyoungJung · 2026-12-17
package org.androidatlas.books

import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import java.io.EOFException
import java.io.IOException
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class Book(val title: String?)
data class Page(val books: List<Book?>?)

interface Catalog {
    @GET("books")
    suspend fun get(@Query("q") query: String, @Query("id") id: Int): Response<Page>
}

fun catalog(base: String = "http://10.0.2.2:18075/"): Catalog =
    Retrofit.Builder()
        .baseUrl(base)
        .client(OkHttpClient.Builder().retryOnConnectionFailure(false).build())
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(Catalog::class.java)

sealed interface Outcome {
    data object Disconnected : Outcome
    data object Invalid : Outcome
    data object Empty : Outcome
    data class Http(val status: Int) : Outcome
    data class Found(val titles: List<String>) : Outcome
}

suspend fun search(api: Catalog, query: String, id: Int): Outcome {
    val response = try {
        api.get(query, id)
    } catch (_: JsonParseException) {
        return Outcome.Invalid
    } catch (_: MalformedJsonException) {
        return Outcome.Invalid
    } catch (_: EOFException) {
        return Outcome.Invalid
    } catch (_: IOException) {
        return Outcome.Disconnected
    }
    return decode(response)
}

fun decode(response: Response<Page>): Outcome {
    if (!response.isSuccessful) return Outcome.Http(response.code())
    val books = response.body()?.books ?: return Outcome.Invalid
    if (books.isEmpty()) return Outcome.Empty
    return Outcome.Found(books.map {
        it?.title?.takeIf(String::isNotBlank) ?: return Outcome.Invalid
    })
}
