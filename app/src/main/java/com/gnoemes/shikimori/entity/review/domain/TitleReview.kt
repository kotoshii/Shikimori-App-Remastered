package com.gnoemes.shikimori.entity.review.domain

import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.rates.domain.RateStatus

/** A review in the site's list of a title's reviews, which says more of it than an author's list. */
data class TitleReview(
        val card: ReviewCard,
        /** Its own page is this topic's. */
        val topicId: Long,
        val userId: Long,
        val nickname: String,
        val avatar: String?,
        /** What the author has in their own list: 1 to 10, null when they gave none. */
        val score: Int?,
        /** Null when the title is not in their list. */
        val status: RateStatus?,
        val commentsCount: Int,
        /** The whole text. */
        val html: String
)

/** [isCensored]: an 18+ title, whose reviews the site shows only to its signed-in users. */
class TitleReviews(val page: Page<TitleReview>, val isCensored: Boolean)
