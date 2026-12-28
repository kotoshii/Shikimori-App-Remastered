package com.gnoemes.shikimori.data.repository.topic

import com.gnoemes.shikimori.data.local.topic.WrittenTopics
import com.gnoemes.shikimori.data.network.TopicApi
import com.gnoemes.shikimori.data.network.TopicWriteApi
import com.gnoemes.shikimori.data.repository.common.SiteLogin
import com.gnoemes.shikimori.data.repository.common.WriteAnswerReader
import com.gnoemes.shikimori.data.repository.topic.converter.ForumResponseConverter
import com.gnoemes.shikimori.data.repository.topic.converter.TopicResponseConverter
import com.gnoemes.shikimori.data.repository.user.UserRepository
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.forum.data.ForumResponse
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.review.domain.ReviewDeletes
import com.gnoemes.shikimori.entity.topic.data.TopicCreateRequest
import com.gnoemes.shikimori.entity.topic.domain.TopicLink
import com.gnoemes.shikimori.entity.topic.domain.TopicLinkEdit
import com.gnoemes.shikimori.utils.network.ShikimoriSiteCookies
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import io.reactivex.Single
import okhttp3.MediaType
import okhttp3.RequestBody
import okhttp3.ResponseBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.lang.reflect.InvocationHandler
import java.lang.reflect.Proxy

/** What a new topic and a change of one send, and how their answers are read: the live ones of 2026-12-24 (the test account, a topic made for it). */
class TopicWritesTest {

    private val gson = Gson()

    private fun fixture(name: String): String =
            (javaClass.getResourceAsStream("/topic_write/$name.json") ?: error("no test file"))
                    .bufferedReader(Charsets.UTF_8).readText()

    private var answer: Response<ResponseBody> = success(fixture("create"))
    private var created: TopicCreateRequest? = null
    private var updated: RequestBody? = null

    private fun json(text: String) = ResponseBody.create(MediaType.parse("application/json"), text)
    private fun success(text: String) = Response.success(json(text))

    //only what the writes ask for; anything else fails the test
    private inline fun <reified T> only(vararg answers: Pair<String, (Array<Any?>) -> Any?>): T {
        val known = answers.toMap()
        val handler = InvocationHandler { _, method, args -> (known[method.name] ?: error("not used: ${method.name}"))(args ?: emptyArray()) }
        return Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java), handler) as T
    }

    private val forums = listOf(
            ForumResponse(1, "Аниме и манга", ForumType.ANIME_AND_MANGA, "/forum/animanga"),
            ForumResponse(8, "Оффтопик", ForumType.OFF_TOPIC, "/forum/offtopic")
    )

    private val written = WrittenTopics()

    private val repository = TopicRepositoryImpl(
            only<TopicApi>("getForums" to { _ -> Single.just(forums) }),
            only<TopicWriteApi>(
                    "create" to { args -> created = args[0] as TopicCreateRequest; Single.just(answer) },
                    "update" to { args -> updated = args[1] as RequestBody; Single.just(answer) },
                    "deleteReview" to { _ -> Single.just(answer) }
            ),
            WriteAnswerReader(gson),
            IgnoredTopics(only(), ShikimoriSiteCookies(), only()),
            OwnTopicTitles(only(), SiteLogin(only(), ShikimoriSiteCookies())),
            only<UserRepository>("getMyUserId" to { _ -> Single.just(1415938L) }),
            written,
            only<TopicResponseConverter>(),
            only<ForumResponseConverter>()
    )

    private fun sentTopic(): JsonObject {
        val text = Buffer().also { updated!!.writeTo(it) }.readUtf8()
        return JsonParser().parse(text).asJsonObject.getAsJsonObject("topic")
    }

    @Test
    fun `a new topic goes to its section and gives its id`() {
        val result = repository.create("Тест", "Текст", ForumType.OFF_TOPIC, TopicLink(Type.ANIME, 1)).blockingGet()

        assertEquals(WriteResult.Done(654470L), result)
        assertEquals("""{"topic":{"title":"Тест","body":"Текст","forum_id":8,"user_id":1415938,"type":"Topic","linked_id":1,"linked_type":"Anime"}}""",
                gson.toJson(created))
    }

    @Test
    fun `a topic with no link sends no field for it`() {
        repository.create("Тест", "Текст", ForumType.ANIME_AND_MANGA, null).blockingGet()

        assertEquals("""{"topic":{"title":"Тест","body":"Текст","forum_id":1,"user_id":1415938,"type":"Topic"}}""", gson.toJson(created))
    }

    @Test
    fun `nothing is sent for a section that the site does not have`() {
        val result = repository.create("Тест", "Текст", ForumType.GAMES, null).blockingGet()

        assertTrue("$result", result is WriteResult.Failed)
        assertNull(created)
    }

    @Test
    fun `a change can set the link, take it off or leave it`() {
        answer = success(fixture("change"))

        assertEquals(WriteResult.Done(654470L), repository.update(654470, "Тест 2", "Текст", TopicLinkEdit.Set(TopicLink(Type.CHARACTER, 5))).blockingGet())
        assertEquals("Character", sentTopic().get("linked_type").asString)
        assertEquals(5L, sentTopic().get("linked_id").asLong)

        repository.update(654470, "Тест 2", "Текст", TopicLinkEdit.Set(null)).blockingGet()
        assertTrue(sentTopic().get("linked_id").isJsonNull)
        assertTrue(sentTopic().get("linked_type").isJsonNull)

        repository.update(654470, "Тест 2", "Текст", TopicLinkEdit.Keep).blockingGet()
        assertEquals("Тест 2", sentTopic().get("title").asString)
        assertEquals("Текст", sentTopic().get("body").asString)
        assertFalse(sentTopic().has("linked_id") || sentTopic().has("linked_type"))
    }

    @Test
    fun `a refusal keeps the server's words`() {
        answer = Response.error(422, json(fixture("empty_title")))

        assertEquals(WriteResult.Refused("Название не может быть пустым"), repository.create(" ", "Текст", ForumType.OFF_TOPIC, null).blockingGet())
    }

    @Test
    fun `the lists that lack a new topic are its section's and the one of all`() {
        repository.create("Тест", "Текст", ForumType.OFF_TOPIC, null).blockingGet()
        assertEquals(listOf(1, 1, 0), listOf(ForumType.OFF_TOPIC, ForumType.ALL, ForumType.ANIME_AND_MANGA).map(written::count))

        answer = Response.error(422, json(fixture("empty_title")))
        repository.create("", "Текст", ForumType.OFF_TOPIC, null).blockingGet()
        assertEquals(1, written.count(ForumType.OFF_TOPIC))
    }

    @Test
    fun `only a change that was taken counts as one, and for its topic alone`() {
        answer = success(fixture("change"))
        repository.update(654470, "Тест 2", "Текст", TopicLinkEdit.Keep).blockingGet()
        assertEquals(listOf(1, 0), listOf(654470L, 1L).map(written::changes))
        assertEquals(0, written.count(ForumType.ALL))

        answer = Response.error(422, json(fixture("empty_title")))
        repository.update(654470, "", "Текст", TopicLinkEdit.Keep).blockingGet()
        assertEquals(1, written.changes(654470))
    }

    @Test
    fun `the lists follow the delete of a review`() {
        val seen = written.reviewDeletes().test()

        answer = success("""{"notice":"Отзыв удалён"}""")
        assertEquals(WriteResult.Done(Unit), repository.deleteReview(1).blockingGet())
        //gone already, as one that was deleted on the site
        answer = Response.error(404, json(""))
        assertEquals(WriteResult.TargetGone, repository.deleteReview(2).blockingGet())
        //refused: an empty answer
        answer = success("")
        assertEquals(WriteResult.Refused(null), repository.deleteReview(3).blockingGet())

        seen.assertValues(
                ReviewDeletes(),
                ReviewDeletes(running = setOf(1)), ReviewDeletes(gone = setOf(1)),
                ReviewDeletes(running = setOf(2), gone = setOf(1)), ReviewDeletes(gone = setOf(1, 2)),
                ReviewDeletes(running = setOf(3), gone = setOf(1, 2)), ReviewDeletes(gone = setOf(1, 2))
        )
    }

    //the archived server's answer to a ban, and to an account younger than a week
    @Test
    fun `an answer with no topic is a refusal`() {
        answer = success("")

        assertEquals(WriteResult.Refused(null), repository.create("Тест", "Текст", ForumType.OFF_TOPIC, null).blockingGet())
    }
}
