package com.gnoemes.shikimori.data.repository.comments

import com.gnoemes.shikimori.data.local.topic.WrittenTopics
import com.gnoemes.shikimori.data.network.CommentApi
import com.gnoemes.shikimori.data.network.CommentWriteApi
import com.gnoemes.shikimori.data.repository.comments.converter.CommentResponseConverterImpl
import com.gnoemes.shikimori.data.repository.common.WriteAnswerReader
import com.gnoemes.shikimori.data.repository.user.converter.UserBriefResponseConverter
import com.gnoemes.shikimori.entity.comment.data.CommentCreateRequest
import com.gnoemes.shikimori.entity.comment.domain.Comment
import com.gnoemes.shikimori.entity.comment.domain.CommentableType
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.gnoemes.shikimori.entity.user.domain.UserImage
import com.gnoemes.shikimori.utils.network.DateTimeResponseConverterImpl
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import io.reactivex.Single
import okhttp3.MediaType
import okhttp3.ResponseBody
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test
import retrofit2.Response
import java.lang.reflect.InvocationHandler
import java.lang.reflect.Proxy

/** What a club's «Рассылка» sends, and how a comment is known to be one. */
class CommentBroadcastTest {

    companion object {
        //the PC has no time zones for Android's Joda-Time: the phone's own cannot be read there
        @BeforeClass
        @JvmStatic
        fun setTimeZone() = DateTimeZone.setDefault(DateTimeZone.UTC)
    }

    //as RetrofitModule makes the app's; only Dagger can call the converter's constructor
    private val gson: Gson = GsonBuilder()
            .registerTypeAdapter(DateTime::class.java,
                    DateTimeResponseConverterImpl::class.java.getDeclaredConstructor().apply { isAccessible = true }.newInstance())
            .create()

    private var sent: CommentCreateRequest? = null
    private var answer: Response<ResponseBody> = Response.success(json(posted("Смотрим в субботу\n[broadcast]")))

    private fun json(text: String) = ResponseBody.create(MediaType.parse("application/json"), text)

    //the live answer to a posted comment, with another text in it
    private fun posted(body: String): String {
        val live = (javaClass.getResourceAsStream("/comment_input/comment_create.json") ?: error("no test file"))
                .bufferedReader(Charsets.UTF_8).readText()
        return JsonParser().parse(live).asJsonObject.apply { addProperty("body", body) }.toString()
    }

    //only what the writes ask for; anything else fails the test
    private inline fun <reified T> only(vararg answers: Pair<String, (Array<Any?>) -> Any?>): T {
        val known = answers.toMap()
        val handler = InvocationHandler { _, method, args -> (known[method.name] ?: error("not used: ${method.name}"))(args ?: emptyArray()) }
        return Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java), handler) as T
    }

    private val user = UserBrief(1, "", null, UserImage(null, null, null, null, null, null, null), DateTime(0), null, null, null, null, null)
    private val written = WrittenTopics()

    private val repository = CommentRepositoryImpl(
            only<CommentApi>(),
            only<CommentWriteApi>("create" to { args -> sent = args[0] as CommentCreateRequest; Single.just(answer) }),
            WriteAnswerReader(gson),
            written,
            CommentResponseConverterImpl(only<UserBriefResponseConverter>("convertResponse" to { _ -> user }))
    )

    private fun done(result: WriteResult<Comment>): Comment = (result as? WriteResult.Done)?.value ?: error("not done: $result")

    @Test
    fun `a broadcast is a comment in the club's topic, marked outside of it`() {
        val comment = done(repository.broadcast(82468, "Смотрим в субботу").blockingGet())

        assertEquals("""{"comment":{"body":"Смотрим в субботу","commentable_id":82468,"commentable_type":"Topic","is_offtopic":false},"broadcast":true}""",
                gson.toJson(sent))
        assertTrue(comment.isBroadcast)
        assertEquals(1, written.changes(82468))
    }

    @Test
    fun `one that the server took as any other comment is known by its text`() {
        answer = Response.success(json(posted("Смотрим в субботу")))

        assertFalse(done(repository.broadcast(82468, "Смотрим в субботу").blockingGet()).isBroadcast)
    }

    @Test
    fun `any other comment sends no field for it`() {
        repository.create(82468, CommentableType.TOPIC, "Текст", isOfftopic = true).blockingGet()

        assertEquals("""{"comment":{"body":"Текст","commentable_id":82468,"commentable_type":"Topic","is_offtopic":true}}""", gson.toJson(sent))
        assertEquals(0, written.changes(82468))
    }

    @Test
    fun `a refused broadcast changes nothing`() {
        answer = Response.error(422, json("""{"errors": ["Защита от спама. Попробуй снова через 2 секунды."]}"""))

        assertEquals(WriteResult.Refused("Защита от спама. Попробуй снова через 2 секунды."), repository.broadcast(82468, "Текст").blockingGet())
        assertEquals(0, written.changes(82468))
    }

    //comment 14243855 of the topic of club 561, live 2026-12-28: it got answers after it was sent
    @Test
    fun `the tag is found also with the server's list of answers after it`() {
        answer = Response.success(json(posted("Ссылка\n[broadcast]\n\n[replies=14245430,14245440,14252982]")))

        assertTrue(done(repository.broadcast(82468, "Ссылка").blockingGet()).isBroadcast)
    }
}
