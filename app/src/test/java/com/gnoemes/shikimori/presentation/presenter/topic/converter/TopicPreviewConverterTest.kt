package com.gnoemes.shikimori.presentation.presenter.topic.converter

import com.gnoemes.shikimori.data.repository.tierlist.converter.TierlistCardsConverter
import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText
import com.gnoemes.shikimori.entity.topic.domain.Critique
import com.gnoemes.shikimori.entity.topic.domain.CritiqueScore
import com.gnoemes.shikimori.entity.topic.domain.CritiqueScore.Kind
import com.gnoemes.shikimori.entity.topic.presentation.TopicPreview
import com.gnoemes.shikimori.presentation.presenter.common.converter.HtmlContentReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The card previews on real api answers: `topic_<id>_footer` and `_body` are fields of `/api/topics` rows
 * (`_list_body`: a collection's, which the list cuts to six titles; its own page has them all), 2026-12-18; the
 * tierlists' 2026-12-21.
 */
class TopicPreviewConverterTest {

    private fun parse(html: String?): RichText = HtmlContentReader { name, nameRu -> nameRu ?: name }.read(html)

    private fun fixture(name: String): RichText {
        val stream = javaClass.getResourceAsStream("/richtext/$name.html") ?: error("no test file $name")
        return parse(stream.bufferedReader(Charsets.UTF_8).readText())
    }

    // A news's and an article's picture

    @Test
    fun `a news with a video and a picture shows the video's frame`() {
        assertEquals(TopicPreview.Picture("https://img.youtube.com/vi/WBKhtUGbMec/hqdefault.jpg", "youtube"),
                picturePreview(fixture("topic_653718_footer")))
    }

    @Test
    fun `a news with pictures only shows the first`() {
        val picture = picturePreview(fixture("topic_653652_footer"))!!
        assertNull(picture.videoHost)
        assertTrue(picture.url, picture.url.endsWith("a9d57ddf856cf41b1fcba2b7779a8e3a6980fa48969df58636ece07e61b4b711.jpg"))
    }

    @Test
    fun `a post with no wall has no picture`() {
        assertNull(picturePreview(parse(null)))
        assertNull(picturePreview(parse("Источник: <a href=\"https://example.com\">сайт</a>")))
    }

    // A collection's posters

    @Test
    fun `a collection shows its first six posters and how many more it has`() {
        val posters = postersPreview(fixture("topic_653463_list_body"))!!
        assertEquals(6, posters.urls.size)
        assertTrue(posters.urls.all { it!!.startsWith("https://") })
        assertTrue(posters.more > 0)
        assertEquals(false, posters.isSpoiler)
    }

    @Test
    fun `a collection marked as spoilers keeps the mark`() {
        val posters = postersPreview(fixture("topic_311030_list_body"))!!
        assertEquals(6, posters.urls.size)
        assertEquals(119, posters.more)
        assertTrue(posters.isSpoiler)
    }

    @Test
    fun `a tierlist's topic shows its first six posters, as a collection`() {
        val posters = postersPreview(fixture("topic_642610_list_body"))!!
        assertEquals(6, posters.urls.size)
        assertTrue(posters.urls.all { it!!.startsWith("https://") })
        assertEquals(43, posters.more)
        assertEquals(false, posters.isSpoiler)
        assertEquals(false, posters.isCensored)
    }

    @Test
    fun `an 18+ tierlist has its mark, apart from the spoilers' one`() {
        val posters = postersPreview(fixture("topic_653506_list_body"))!!
        assertEquals(6, posters.urls.size)
        assertTrue(posters.more > 0)
        assertEquals(false, posters.isSpoiler)
        assertTrue(posters.isCensored)
    }

    @Test
    fun `a tierlist can have both marks`() {
        val stream = javaClass.getResourceAsStream("/richtext/topic_653506_list_body.html")!!
        val html = stream.bufferedReader(Charsets.UTF_8).readText().replace("is-censored", "is-spoilers is-censored")
        val posters = postersPreview(parse(html))!!
        assertTrue(posters.isSpoiler)
        assertTrue(posters.isCensored)
    }

    @Test
    fun `the cards of the site's list of tierlists have the same posters`() {
        val stream = javaClass.getResourceAsStream("/tierlist/catalog_page.html")!!
        val posters = TierlistCardsConverter().convertList(stream.bufferedReader(Charsets.UTF_8).readText())
                .map { postersPreview(parse(it.postersHtml))!! }

        assertTrue(posters.all { preview -> preview.urls.size == 6 && preview.urls.all { it!!.startsWith("https://") } })
        assertEquals(137, posters.first().more)
        assertEquals(listOf(false, false, true, false), posters.map { it.isSpoiler })
        assertEquals(listOf(false, false, false, true), posters.map { it.isCensored })
    }

    @Test
    fun `text with no cards has no posters`() {
        assertNull(postersPreview(parse("Топик обсуждения коллекции.")))
    }

    // A contest's start and finish

    @Test
    fun `a started contest has its name and facts`() {
        assertEquals(TopicPreview.Contest(
                "Лучший аниме-фильм 2024-2025 гг",
                listOf("Число участников: 32", "Число раундов: 8", "Условия турнира: Швейцарская система",
                        "Даты: 04.10.2026 – 19.10.2026"),
                emptyList()), contestPreview(fixture("topic_646701_body")))
    }

    @Test
    fun `a finished contest has its winners in order, without their places`() {
        val contest = contestPreview(fixture("topic_648263_body"))!!
        assertEquals("Лучший аниме-фильм 2024-2025 гг", contest.name)
        assertEquals(listOf("Условия турнира: Швейцарская система", "Даты: 04.10.2026 – 19.10.2026"), contest.facts)
        assertEquals(listOf("Человек-бензопила: Резе",
                "Клинок, рассекающий демонов: Бесконечный замок — Возвращение Акадзы", "Оглянись"), contest.winners.take(3))
        assertTrue(contest.winners.none { it.first().isDigit() })
    }

    @Test
    fun `a contest written some other way has no preview`() {
        assertNull(contestPreview(parse("Топик обсуждения <a href=\"/contests/185\">турнира</a>.")))
        assertNull(contestPreview(parse(null)))
    }

    // A critique's scores

    @Test
    fun `a critique shows the first two scores its author gave`() {
        val scores = listOf(CritiqueScore(Kind.CHARACTERS, 7), CritiqueScore(Kind.MUSIC, 9), CritiqueScore(Kind.OVERALL, 8))
        assertEquals(TopicPreview.Scores(scores.take(2)), scoresPreview(critique(scores)))
    }

    @Test
    fun `a critique without scores has no preview`() {
        assertNull(scoresPreview(critique(emptyList())))
        assertNull(scoresPreview(null))
    }

    private fun critique(scores: List<CritiqueScore>) =
            Critique(object : LinkedContent(1, Type.ANIME, null, "Title") {}, scores, votesFor = 3, votesAgainst = 1)
}
