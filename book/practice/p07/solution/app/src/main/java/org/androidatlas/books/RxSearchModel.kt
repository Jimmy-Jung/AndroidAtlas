// JunyoungJung · 2026-12-17
package org.androidatlas.books

import androidx.lifecycle.ViewModel
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.core.Scheduler
import io.reactivex.rxjava3.core.Single
import io.reactivex.rxjava3.disposables.Disposable
import io.reactivex.rxjava3.observers.DisposableSingleObserver
import java.io.EOFException
import java.io.IOException
import com.google.gson.stream.MalformedJsonException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

fun interface RxCatalog {
    @GET("books")
    fun get(@Query("q") query: String, @Query("id") id: Int): Single<Response<Page>>
}

fun rxCatalog(): RxCatalog = Retrofit.Builder()
    .baseUrl("http://10.0.2.2:18075/")
    .client(OkHttpClient.Builder().retryOnConnectionFailure(false).build())
    .addConverterFactory(GsonConverterFactory.create())
    .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
    .build()
    .create(RxCatalog::class.java)

class RxSearchModel(
    private val api: RxCatalog = rxCatalog(),
    private val main: Scheduler = AndroidSchedulers.mainThread()
) : ViewModel() {
    private val current = MutableStateFlow(SearchState())
    val state = current.asStateFlow()

    private val pending = mutableMapOf<Int, Disposable>()

    fun submit(query: String) {
        val previous = current.value
        val id = previous.id + 1
        current.value = SearchState(id, query, events = previous.events).record("요청 #$id $query")
        val observer = object : DisposableSingleObserver<Outcome>() {
            override fun onSuccess(result: Outcome) = finish(id, result)
            override fun onError(error: Throwable) {
                val result = when (error) {
                    is EOFException, is MalformedJsonException -> Outcome.Invalid
                    is IOException -> Outcome.Disconnected
                    else -> Outcome.Invalid
                }
                finish(id, result)
            }
        }
        pending[id] = observer
        api.get(query, id)
            .map(::decode)
            .observeOn(main)
            .subscribe(observer)
    }

    private fun finish(id: Int, result: Outcome) {
        pending.remove(id)
        val screen = current.value
        val event = if (result == Outcome.Disconnected) "통신 실패" else "응답"
        current.value = if (screen.id == id && screen.loading) {
            screen.copy(result = result).record("$event #$id 표시")
        } else {
            screen.record("$event #$id 제외")
        }
    }

    fun cancel() {
        val request = current.value
        if (!request.loading) return
        current.value = request.copy(cancelled = true).record("취소 #${request.id}")
        pending.remove(request.id)?.dispose()
    }

    fun retry() {
        val request = current.value
        if (request.canRetry) submit(request.query)
    }

    override fun onCleared() {
        pending.values.forEach { it.dispose() }
        pending.clear()
    }
}
