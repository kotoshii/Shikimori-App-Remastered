package com.gnoemes.shikimori.data.repository.common

import com.gnoemes.shikimori.data.network.SiteApi
import io.reactivex.Single
import okhttp3.MediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.lang.reflect.InvocationHandler
import java.lang.reflect.Proxy

class SiteCheckTest {

    private val asked = ArrayList<Any?>()

    private fun check(answer: Single<Response<ResponseBody>>): SiteCheck {
        val handler = InvocationHandler { _, method, args ->
            check(method.name == "getAnswer") { "not used: ${method.name}" }
            asked.add(args.single())
            answer
        }
        return SiteCheck(Proxy.newProxyInstance(SiteApi::class.java.classLoader, arrayOf(SiteApi::class.java), handler) as SiteApi)
    }

    //[address]: the last one, after the redirects
    private fun answer(code: Int, address: String): Single<Response<ResponseBody>> {
        val body = ResponseBody.create(MediaType.parse("application/json"), "{}")
        val raw = okhttp3.Response.Builder()
                .request(Request.Builder().url(address).build())
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message("")
                .build()
        return Single.just(if (raw.isSuccessful) Response.success(body, raw) else Response.error(body, raw))
    }

    @Test
    fun `asks the api on the domain, over https`() {
        check(answer(200, "https://shikimori.io/api/animes/1")).check("shikimori.io").test().assertValue("shikimori.io")
        assertEquals(listOf<Any?>("https://shikimori.io/api/animes/1"), asked)
    }

    @Test
    fun `gives the domain it was redirected to`() {
        check(answer(200, "https://shikimori.io/api/animes/1")).check("shikimori.one").test().assertValue("shikimori.io")
        check(answer(200, "https://www.example.com/api/animes/1")).check("example.com").test().assertValue("www.example.com")
    }

    @Test
    fun `anything but 200 over https is an error`() {
        check(answer(404, "https://google.com/api/animes/1")).check("google.com").test().assertError(HttpException::class.java)
        check(answer(204, "https://example.com/api/animes/1")).check("example.com").test().assertError(HttpException::class.java)
        check(answer(200, "http://example.com/api/animes/1")).check("example.com").test().assertError(HttpException::class.java)
        check(Single.error(IOException())).check("example.com").test().assertError(IOException::class.java)
    }
}
