package com.gnoemes.shikimori.data.repository.review.converter

import com.gnoemes.shikimori.entity.rates.domain.RateStatus
import com.gnoemes.shikimori.entity.review.domain.ReviewCard
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.entity.review.domain.TitleReview
import org.joda.time.DateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * On a real answer, 2026-12-28: `title_reviews` is two cards of `/animes/52991/reviews/page/1.json` and one of `/ranobe/55215/…`,
 * with other texts in the reviews' place.
 */
class TitleReviewsTest {

    private val converter = ReviewCardsConverter()

    private val page: String = (javaClass.getResourceAsStream("/review/title_reviews.html") ?: error("no test file"))
            .bufferedReader(Charsets.UTF_8).readText()

    private val reviews = listOf(
            TitleReview(
                    ReviewCard(142216, ReviewOpinion.NEGATIVE, 12, 17, DateTime("2026-12-10T11:10:13.609+03:00")),
                    653018, 1767685, "Kadonnut", "https://img.shikiimg.com/system/users/x160/1767685.png?1770337225",
                    2, RateStatus.DROPPED, 2, "<strong>Текст</strong> отзыва.<br class=\"br\"><br class=\"br\">Вторая строка."
            )
    )

    @Test
    fun `a card gives all that the app shows`() {
        assertEquals(reviews.first(), converter.convertTitleReviews(page).first())
    }

    @Test
    fun `a list entry can have no score, and there can be no entry`() {
        val (scored, unscored, missing) = converter.convertTitleReviews(page)
        assertEquals(2 to RateStatus.DROPPED, scored.score to scored.status)
        assertEquals(null to RateStatus.COMPLETED, unscored.score to unscored.status)
        assertEquals(null to null, missing.score to missing.status)
        assertEquals(listOf(ReviewOpinion.NEGATIVE, ReviewOpinion.NEUTRAL, ReviewOpinion.POSITIVE), listOf(scored, unscored, missing).map { it.card.opinion })
    }

    @Test
    fun `what a review's text looks like does not count`() {
        val text = """<header><div class="review-info"><div class="opinion neutral"></div><div class="user-rate"><i class="stars score score-10"></i></div></div></header>
            <div class="b-status-line"><span class="votes-for">900</span><span class="comments">900</span></div><b class="missing"></b>"""
        val changed = converter.convertTitleReviews(page.replace("""itemprop="text">""", """itemprop="text">$text"""))
        assertEquals(converter.convertTitleReviews(page).map { it.copy(html = "") }, changed.map { it.copy(html = "") })
    }

    @Test
    fun `an empty list says so`() {
        assertEquals(emptyList<TitleReview>(), converter.convertTitleReviews("""<div class="b-nothing_here">Нет отзывов</div>"""))
        assertThrows(IllegalStateException::class.java) { converter.convertTitleReviews("") }
        assertThrows(IllegalStateException::class.java) { converter.convertTitleReviews(null) }
    }

    @Test
    fun `a card without one of its values fails the page`() {
        val changes = mapOf(
                "\"opinion negative\"" to "\"opinion bad\"",
                "votes-for" to "votes",
                "votes-against" to "votes",
                "class=\"comments\"" to "class=\"replies\"",
                "<time" to "<span",
                "data-track_topic" to "data-topic",
                "data-user_id" to "data-user",
                "data-user_nickname" to "data-nickname",
                "author-link" to "author",
                "score-2" to "score",
                "b-add_to_list dropped" to "b-add_to_list left",
                "class=\"missing\"" to "class=\"none\"",
                "class=\"body\"" to "class=\"text\""
        )
        changes.forEach { (old, new) ->
            assert(old in page) { old }
            assertThrows(old, RuntimeException::class.java) { converter.convertTitleReviews(page.replace(old, new)) }
        }
    }
}
