package com.gnoemes.shikimori.data.repository.review.converter

import com.gnoemes.shikimori.entity.review.domain.ReviewCard
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import org.joda.time.DateTime
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import javax.inject.Inject

/**
 * Reads the cards in the site's lists of reviews. A card without one of its values, or a page without a card, means that the
 * site has changed its HTML: the whole page fails, never half of it. tools/check_reviews.py looks for the same places.
 */
class ReviewCardsConverter @Inject constructor() {

    fun convert(html: String?): List<ReviewCard> {
        if (html.isNullOrBlank()) return emptyList()
        val articles = Jsoup.parseBodyFragment(html).select("article.b-review-topic")
        check(articles.isNotEmpty()) { "no reviews in a page that is not empty" }
        return articles.map { convertCard(it) }
    }

    //from the card's own places only: a review's text can have any class in it
    private fun convertCard(article: Element) = ReviewCard(
            checkNotNull(REVIEW_ID.find(article.attr("data-url"))) { "no id in the review of the topic ${article.id()}" }.groupValues[1].toLong(),
            opinionOf(article),
            article.countOf("> .inner > .b-status-line .votes-for"),
            article.countOf("> .inner > .b-status-line .votes-against"),
            DateTime(article.first("> .inner > .b-status-line .created_at time[datetime]").attr("datetime"))
    )

    private fun opinionOf(article: Element): ReviewOpinion {
        val classes = article.select("> .inner > header .b-anime_status_tag").flatMap { it.classNames() }
        return checkNotNull(OPINIONS.entries.find { it.key in classes }?.value) { "no opinion in the review of the topic ${article.id()}" }
    }

    private fun Element.countOf(query: String): Int = first(query).text().trim().toInt()

    private fun Element.first(query: String): Element =
            checkNotNull(select(query).first()) { "no $query in the review of the topic ${id()}" }

    private companion object {
        //«https://shikimori.io/animes/49818-guimi-zhi-zhu-xiaochou-pian/reviews/141657»
        val REVIEW_ID = Regex("""/reviews/(\d+)$""")

        val OPINIONS = mapOf(
                "review-positive" to ReviewOpinion.POSITIVE,
                "review-neutral" to ReviewOpinion.NEUTRAL,
                "review-negative" to ReviewOpinion.NEGATIVE
        )
    }
}
