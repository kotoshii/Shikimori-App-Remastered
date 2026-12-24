package com.gnoemes.shikimori.data.repository.common

import com.gnoemes.shikimori.entity.app.domain.exceptions.NetworkException
import com.gnoemes.shikimori.entity.app.domain.exceptions.ServiceCodeException
import com.gnoemes.shikimori.entity.comment.data.CommentResponse
import com.gnoemes.shikimori.entity.comment.domain.CommentableType
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.report.domain.ReportAnswer
import com.gnoemes.shikimori.utils.network.DateTimeResponseConverterImpl
import com.google.gson.GsonBuilder
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * The answers of the comment input's writes, read into one result (P15-T1 spec §4.3). The test files are
 * the live answers to the test account's writes in topic 82468, 2026-12-21 (all from Django); the
 * refusals the live check did not reach are built from the archived source's shapes.
 */
class WriteAnswerReaderTest {

    companion object {
        //the PC has no time zones for Android's Joda-Time: the phone's own cannot be read there
        @BeforeClass
        @JvmStatic
        fun setTimeZone() = DateTimeZone.setDefault(DateTimeZone.UTC)
    }

    //as RetrofitModule makes the app's; only Dagger can call the converter's constructor
    private val reader = WriteAnswerReader(GsonBuilder()
            .registerTypeAdapter(DateTime::class.java,
                    DateTimeResponseConverterImpl::class.java.getDeclaredConstructor().apply { isAccessible = true }.newInstance())
            .create())

    private fun fixture(name: String): String =
            (javaClass.getResourceAsStream("/comment_input/$name.json") ?: error("no test file"))
                    .bufferedReader(Charsets.UTF_8).readText()

    private fun comment(code: Int, body: String?) = reader.read(code, body, reader::comment)

    private fun done(result: WriteResult<CommentResponse>): CommentResponse =
            (result as? WriteResult.Done)?.value ?: error("not done: $result")

    @Test
    fun `a posted comment is done, with the comment as the server saved it`() {
        val posted = done(comment(201, fixture("comment_create")))
        assertEquals(14316851L, posted.id)
        assertEquals(82468L, posted.commentableId)
        assertEquals(CommentableType.TOPIC, posted.commentableType)
        assertEquals("SAUChan", posted.user.nickname)
        assertTrue(posted.bodyHtml!!.contains("b-image"))
    }

    @Test
    fun `an edited comment is done, with its new text`() {
        val edited = done(comment(200, fixture("comment_update")))
        assertEquals(14316851L, edited.id)
        assertTrue(edited.body!!.startsWith("Проверка изменения"))
    }

    @Test
    fun `a refusal gives the server's words`() {
        assertEquals(WriteResult.Refused("Защита от спама. Попробуй снова через 2 секунды."),
                comment(422, """{"errors": ["Защита от спама. Попробуй снова через 2 секунды."]}"""))
    }

    @Test
    fun `the live server's stock English refusal takes the app's text for a refused request`() {
        assertEquals(WriteResult.Refused(null, byParameters = true), comment(422, fixture("comment_create_too_short")))
    }

    @Test
    fun `a stock line next to a readable one gives the readable one`() {
        assertEquals(WriteResult.Refused("Защита от спама"), comment(422, """{"errors": ["Invalid parameters", "Защита от спама"]}"""))
    }

    @Test
    fun `several refusal lines are one per line`() {
        assertEquals(WriteResult.Refused("Первая\nВторая"), comment(422, """{"errors": ["Первая", " ", "Вторая "]}"""))
    }

    @Test
    fun `a refusal with no lines takes the app's text`() {
        assertEquals(WriteResult.Refused(null), comment(422, """{"errors": []}"""))
        assertEquals(WriteResult.Refused(null), comment(422, ""))
    }

    @Test
    fun `an upload's refusal, a plain array, gives its words too`() {
        assertEquals(WriteResult.Refused("Файл слишком большой"), reader.read(422, """["Файл слишком большой"]""", reader::bbcode))
    }

    @Test
    fun `a 403 gives its message, but not the stock English one`() {
        assertEquals(WriteResult.Refused("Вы забанены"), comment(403, """{"message": "Вы забанены", "code": 403}"""))
        assertEquals(WriteResult.Refused(null),
                comment(403, """{"message": "You are not authorized to access this page.", "code": 403}"""))
    }

    @Test
    fun `a delete is done when the server says so, and an empty answer is a refusal`() {
        assertEquals(WriteResult.Done("Комментарий удалён"), reader.read(200, fixture("comment_delete"), reader::notice))
        assertEquals(WriteResult.Refused(null), reader.read(200, "", reader::notice))
        assertEquals(WriteResult.TargetGone, reader.read(404, fixture("comment_get_deleted_404"), reader::notice))
    }

    @Test
    fun `a 404 means the target is gone`() {
        assertEquals(WriteResult.TargetGone, comment(404, fixture("comment_get_deleted_404")))
    }

    //the live answer to an upload, 2026-12-23
    @Test
    fun `a limit on uploads gives the server's words, and is told from other refusals`() {
        val body = """["\u0421\u043b\u0438\u0448\u043a\u043e\u043c \u043c\u043d\u043e\u0433\u043e \u0437\u0430\u0433\u0440\u0443\u0437\u043e\u043a, \u043f\u043e\u043f\u0440\u043e\u0431\u0443\u0439\u0442\u0435 \u043f\u043e\u0437\u0436\u0435"]"""
        assertEquals(WriteResult.Refused("Слишком много загрузок, попробуйте позже", isLimit = true), reader.read(429, body, reader::bbcode))
    }

    @Test
    fun `a 429 without words is a failure with its code`() {
        listOf("Retry later\n", "", null, "[]").forEach {
            val result = reader.read(429, it, reader::bbcode)
            assertEquals(429, ((result as WriteResult.Failed).error as ServiceCodeException).serviceCode)
        }
    }

    @Test
    fun `a 2xx without the saved comment is a refusal with the app's text`() {
        val posted = fixture("comment_create")
        assertEquals(WriteResult.Refused(null), comment(201, ""))
        assertEquals(WriteResult.Refused(null), comment(201, "null"))
        assertEquals(WriteResult.Refused(null), comment(201, "<html></html>"))
        assertEquals(WriteResult.Refused(null), comment(201, posted.replace("\"id\":14316851,", "\"id\":null,")))
        assertEquals(WriteResult.Refused(null), comment(201, posted.replace("\"id\":14316851,", "\"id\":0,")))
        assertEquals(WriteResult.Refused(null), comment(201, posted.replace(Regex(""","user":\{.*\}\}$"""), "}")))
    }

    @Test
    fun `a server failure is a failure with its code`() {
        val result = comment(502, "<html>Bad Gateway</html>")
        assertEquals(502, ((result as WriteResult.Failed).error as ServiceCodeException).serviceCode)
    }

    @Test
    fun `a write with no answer is a failure, as the app's other requests`() {
        assertEquals(NetworkException.Kind.TIMEOUT,
                ((reader.failed(SocketTimeoutException()) as WriteResult.Failed).error as NetworkException).kind)
        assertEquals(NetworkException.Kind.NO_CONNECTION,
                ((reader.failed(IOException()) as WriteResult.Failed).error as NetworkException).kind)
    }

    @Test
    fun `a changed mark is done with what it is now`() {
        //the live answers to an own new comment's mark, 2026-12-24
        assertEquals(WriteResult.Done(ReportAnswer(true, listOf(14322945))),
                reader.read(200, """{"kind": "offtopic", "value": true, "affected_ids": [14322945]}""", reader::offtopic))
        assertEquals(WriteResult.Done(ReportAnswer(false, listOf(14322945))),
                reader.read(200, """{"kind": "offtopic", "value": false, "affected_ids": [14322945]}""", reader::offtopic))
        //the archived server's to a mark that the moderators will decide on
        assertEquals(WriteResult.Done(ReportAnswer(false, emptyList())),
                reader.read(200, """{"kind": "offtopic", "value": false, "affected_ids": []}""", reader::offtopic))
        assertEquals(WriteResult.Refused(null), reader.read(200, "{}", reader::offtopic))
    }

    @Test
    fun `an ignore says whether the topic is ignored now`() {
        //live, 2026-12-24
        assertEquals(WriteResult.Done(true), reader.read(200, """{"topic_id": "654370", "is_ignored": true}""", reader::ignored))
        assertEquals(WriteResult.Done(false), reader.read(200, """{"topic_id": "654370", "is_ignored": false}""", reader::ignored))
        assertEquals(WriteResult.Refused(null), reader.read(200, "{}", reader::ignored))
    }

    @Test
    fun `an upload is done with its tag`() {
        assertEquals(WriteResult.Done("[image=3621569]"), reader.read(200, fixture("upload_200"), reader::bbcode))
        assertEquals(WriteResult.Refused(null), reader.read(200, """{"bbcode": ""}""", reader::bbcode))
    }

    @Test
    fun `a preview is done with the rendered text`() {
        val html = (reader.read(200, fixture("preview_200"), reader::html) as WriteResult.Done).value
        assertTrue(html.startsWith("<strong>Проверка</strong>"))
    }
}
