package com.gnoemes.shikimori.data.repository.review.converter

import com.gnoemes.shikimori.data.repository.common.largeAvatar
import com.gnoemes.shikimori.entity.rates.domain.RateStatus
import com.gnoemes.shikimori.entity.review.domain.ReviewCard
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.entity.review.domain.TitleReview
import org.joda.time.DateTime
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import javax.inject.Inject

/**
 * Reads the cards in the site's lists of reviews: an author's and a title's. A card without one of its values, or a page without a
 * card, means that the site has changed its HTML: the whole page fails, never half of it. tools/check_reviews.py looks for the same
 * places.
 */
class ReviewCardsConverter @Inject constructor() {

    /** A page of an author's list; past its last page there is nothing. */
    fun convert(html: String?): List<ReviewCard> {
        if (html.isNullOrBlank()) return emptyList()
        val articles = Jsoup.parseBodyFragment(html).select(CARD)
        check(articles.isNotEmpty()) { "no reviews in a page that is not empty" }
        return articles.map { convertCard(it) }
    }

    /** A page of a title's list. One with no reviews says so: «Нет отзывов». */
    fun convertTitleReviews(html: String?): List<TitleReview> {
        val page = Jsoup.parseBodyFragment(html.orEmpty())
        //the texts as they came: else jsoup puts line breaks of its own into them
        page.outputSettings().prettyPrint(false)
        val articles = page.select(CARD)
        check(articles.isNotEmpty() || page.select(".b-nothing_here").isNotEmpty()) { "no reviews in a page that is not empty" }
        return articles.map { convertTitleReview(it) }
    }

    //from the card's own places only: a review's text can have any class in it
    private fun convertCard(article: Element): ReviewCard {
        val line = article.statusLine()
        return ReviewCard(
                checkNotNull(REVIEW_ID.find(article.attr("data-url"))) { "no id in the review of the topic ${article.id()}" }.groupValues[1].toLong(),
                opinionOf(article),
                line.first(".votes-for").number(),
                line.first(".votes-against").number(),
                DateTime(line.first(".created_at time[datetime]").attr("datetime"))
        )
    }

    private fun convertTitleReview(article: Element): TitleReview {
        val rate = article.select("> .inner > header .review-info .user-rate").first()
        //the site says it when the author has no list entry
        if (rate == null) article.first("> .inner > header .review-info .user-rate-label .missing")
        return TitleReview(
                convertCard(article),
                article.attr("data-track_topic").toLong(),
                article.attr("data-user_id").toLong(),
                article.attr("data-user_nickname").also { check(it.isNotBlank()) { "no author in the review of the topic ${article.id()}" } },
                largeAvatar(article.first("> .inner > header a.author-link img[src]").attr("src")),
                rate?.let(::scoreOf),
                rate?.let(::statusOf),
                article.statusLine().first(".comments").number(),
                article.first("> .inner div.body").html()
        )
    }

    //the author's list has it under the header, the title's inside
    private fun Element.statusLine(): Element =
            select("> .inner > .b-status-line").first() ?: first("> .inner > header .b-status-line")

    //in the author's list a tag, in the title's a picture
    private fun opinionOf(article: Element): ReviewOpinion {
        val tag = article.select("> .inner > header .b-anime_status_tag").flatMap { it.classNames() }
        val picture = article.select("> .inner > header .review-info .opinion").flatMap { it.classNames() }
        return checkNotNull(ReviewOpinion.values().find { "review-${it.key}" in tag || it.key in picture }) {
            "no opinion in the review of the topic ${article.id()}"
        }
    }

    //score-0: in the list, without a score
    private fun scoreOf(rate: Element): Int? {
        val score = rate.first(".stars.score").classNames().mapNotNull { SCORE.find(it) }.firstOrNull()
        return checkNotNull(score) { "no score in the review's list entry" }.groupValues[1].toInt().takeIf { it > 0 }
    }

    private fun statusOf(rate: Element): RateStatus {
        val classes = rate.first(".b-add_to_list").classNames()
        return checkNotNull(RateStatus.values().find { it.status in classes }) { "no status in the review's list entry" }
    }

    private fun Element.number(): Int = text().trim().toInt()

    private fun Element.first(query: String): Element =
            checkNotNull(select(query).first()) { "no $query in the review of the topic ${id()}" }

    private companion object {
        const val CARD = "article.b-review-topic"

        //«https://shikimori.io/animes/49818-guimi-zhi-zhu-xiaochou-pian/reviews/141657»
        val REVIEW_ID = Regex("""/reviews/(\d+)$""")

        val SCORE = Regex("""^score-(\d+)$""")
    }
}
