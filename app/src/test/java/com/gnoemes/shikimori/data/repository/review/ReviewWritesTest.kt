package com.gnoemes.shikimori.data.repository.review

import com.gnoemes.shikimori.data.local.topic.WrittenTopics
import com.gnoemes.shikimori.data.network.TopicWriteApi
import com.gnoemes.shikimori.data.repository.common.SiteLogin
import com.gnoemes.shikimori.data.repository.common.WriteAnswerReader
import com.gnoemes.shikimori.data.repository.review.converter.ReviewCardsConverter
import com.gnoemes.shikimori.data.repository.topic.IgnoredTopics
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.review.domain.OwnReview
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.entity.review.domain.ReviewedTitle
import com.gnoemes.shikimori.utils.network.ShikimoriSiteCookies
import com.google.gson.Gson
import io.reactivex.Single
import okhttp3.MediaType
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response
import java.lang.reflect.InvocationHandler
import java.lang.reflect.Proxy

/** What a new review and a change of one send, and how their answers are read: the live ones of 2026-12-29 (the test account, reviews made for it). */
class ReviewWritesTest {

    private val gson = Gson()

    private fun fixture(name: String): String =
            (javaClass.getResourceAsStream("/review_write/$name.json") ?: error("no test file"))
                    .bufferedReader(Charsets.UTF_8).readText()

    private fun json(text: String) = ResponseBody.create(MediaType.parse("application/json"), text)

    private var answer: Response<ResponseBody> = Response.success(json(fixture("create")))
    private var sent = ""

    //only what the writes ask for; anything else fails the test
    private inline fun <reified T> only(vararg answers: Pair<String, (Array<Any?>) -> Any?>): T {
        val known = answers.toMap()
        val handler = InvocationHandler { _, method, args -> (known[method.name] ?: error("not used: ${method.name}"))(args ?: emptyArray()) }
        return Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java), handler) as T
    }

    private val written = WrittenTopics()

    private val repository = ReviewRepositoryImpl(
            only(),
            ReviewCardsConverter(),
            SiteLogin(only(), ShikimoriSiteCookies()),
            IgnoredTopics(only(), ShikimoriSiteCookies(), only()),
            only<TopicWriteApi>(
                    "createReview" to { args -> sent = gson.toJson(args[0]); Single.just(answer) },
                    "updateReview" to { args -> sent = "${args[0]} ${gson.toJson(args[1])}"; Single.just(answer) }
            ),
            WriteAnswerReader(gson),
            written
    )

    private val anime = ReviewedTitle(Type.ANIME, 23909)
    private val own = OwnReview(142797, topicId = 654411, title = anime)

    @Test
    fun `a new review of an anime gives its id`() {
        assertEquals(WriteResult.Done(142797L), repository.create(anime, ReviewOpinion.NEUTRAL, "Текст").blockingGet())
        assertEquals("""{"review":{"anime_id":23909,"opinion":"neutral","body":"Текст"}}""", sent)
    }

    @Test
    fun `a manga and a ranobe go as a manga`() {
        listOf(Type.MANGA, Type.RANOBE).forEach { type ->
            repository.create(ReviewedTitle(type, 4154), ReviewOpinion.POSITIVE, "Текст").blockingGet()
            assertEquals("""{"review":{"manga_id":4154,"opinion":"positive","body":"Текст"}}""", sent)
        }
    }

    @Test
    fun `a change of the text alone sends no opinion`() {
        answer = Response.success(json(fixture("change")))

        assertEquals(WriteResult.Done(142797L), repository.update(own, null, "Текст 2").blockingGet())
        assertEquals("""142797 {"review":{"body":"Текст 2"}}""", sent)

        repository.update(own, ReviewOpinion.NEGATIVE, "Текст 2").blockingGet()
        assertEquals("""142797 {"review":{"opinion":"negative","body":"Текст 2"}}""", sent)
    }

    @Test
    fun `a refusal keeps the server's words`() {
        answer = Response.error(422, json(fixture("short")))
        assertEquals(WriteResult.Refused("Текст слишком короткий (минимум 230 символов, сейчас 16)"),
                repository.create(anime, ReviewOpinion.NEUTRAL, "Слишком коротко.").blockingGet())

        answer = Response.error(422, json(fixture("second")))
        assertEquals(WriteResult.Refused("Ты уже написал отзыв на это аниме"), repository.create(anime, ReviewOpinion.NEUTRAL, "Текст").blockingGet())
    }

    @Test
    fun `only a review that was taken counts, and for its title alone`() {
        answer = Response.error(422, json(fixture("second")))
        repository.create(anime, ReviewOpinion.NEUTRAL, "Текст").blockingGet()
        assertEquals(emptyList<ReviewOpinion?>(), written.reviewWrites(anime))

        answer = Response.success(json(fixture("create")))
        repository.create(anime, ReviewOpinion.NEUTRAL, "Текст").blockingGet()
        assertEquals(listOf(ReviewOpinion.NEUTRAL), written.reviewWrites(anime))
        //another title with the same number
        assertEquals(emptyList<ReviewOpinion?>(), written.reviewWrites(ReviewedTitle(Type.MANGA, anime.id)))
    }

    @Test
    fun `a change that was taken is one for the review's page and its title's lists`() {
        answer = Response.error(422, json(fixture("short")))
        repository.update(own, null, "Слишком коротко.").blockingGet()
        assertEquals(0, written.changes(own.topicId))
        assertEquals(emptyList<ReviewOpinion?>(), written.reviewWrites(anime))

        answer = Response.success(json(fixture("change")))
        repository.update(own, null, "Текст 2").blockingGet()
        assertEquals(1, written.changes(own.topicId))
        assertEquals(listOf(null), written.reviewWrites(anime))

        //its page did not say which title it is of
        answer = Response.success(json(fixture("change")))
        repository.update(own.copy(title = null), null, "Текст 2").blockingGet()
        assertEquals(2, written.changes(own.topicId))
        assertEquals(listOf(null), written.reviewWrites(anime))

        answer = Response.success(json(fixture("change")))
        repository.update(own, ReviewOpinion.NEGATIVE, "Текст 2").blockingGet()
        assertEquals(listOf(null, ReviewOpinion.NEGATIVE), written.reviewWrites(anime))
    }
}
