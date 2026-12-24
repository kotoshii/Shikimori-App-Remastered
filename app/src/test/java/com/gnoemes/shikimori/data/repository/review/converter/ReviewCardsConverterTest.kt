package com.gnoemes.shikimori.data.repository.review.converter

import com.gnoemes.shikimori.entity.review.domain.ReviewCard
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import org.joda.time.DateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** On a real answer, 2026-12-24: `user_reviews` is three cards of `/kalkman/reviews/page/1.json`, without the reviews' texts. */
class ReviewCardsConverterTest {

    private val converter = ReviewCardsConverter()

    private val page: String = (javaClass.getResourceAsStream("/review/user_reviews.html") ?: error("no test file"))
            .bufferedReader(Charsets.UTF_8).readText()

    private val cards = listOf(
            ReviewCard(141841, ReviewOpinion.POSITIVE, 1, 0, DateTime("2026-11-22T00:30:09.368+03:00")),
            ReviewCard(141657, ReviewOpinion.NEGATIVE, 21, 34, DateTime("2026-11-15T01:26:16.871+03:00")),
            ReviewCard(141371, ReviewOpinion.NEUTRAL, 2, 1, DateTime("2026-11-06T03:04:29.635+03:00"))
    )

    @Test
    fun `every card gives its opinion and votes`() {
        assertEquals(cards, converter.convert(page))
    }

    @Test
    fun `what a review's text looks like does not count`() {
        val text = """<div class="b-anime_status_tag review-negative"></div><header><i class="b-anime_status_tag review-negative"></i></header>
            <div class="b-status-line"><span class="votes-for">900</span><span class="votes-against">900</span></div><i class="created_at"><time datetime="2020-01-01"></time></i>"""
        val body = """itemprop="articleBody">"""
        assertEquals(cards, converter.convert(page.replace(body, body + text)))
    }

    @Test
    fun `past the last page there are no cards`() {
        assertEquals(emptyList<ReviewCard>(), converter.convert(""))
        assertEquals(emptyList<ReviewCard>(), converter.convert(null))
    }

    @Test
    fun `a card without one of its values fails the page`() {
        val changes = mapOf(
                "review-neutral" to "neutral",
                "votes-for" to "votes",
                "votes-against" to "votes",
                "<time" to "<span",
                "/reviews/141371\"" to "/reviews/new\""
        )
        changes.forEach { (old, new) ->
            assertThrows(old, IllegalStateException::class.java) { converter.convert(page.replace(old, new)) }
        }
    }

    @Test
    fun `a page whose cards are not known any more fails`() {
        assertThrows(IllegalStateException::class.java) { converter.convert(page.replace("b-review-topic", "review-card")) }
    }
}
