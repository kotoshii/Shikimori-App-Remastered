package com.gnoemes.shikimori.data.repository.review

import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.review.domain.OwnReview
import com.gnoemes.shikimori.entity.review.domain.ReviewCard
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.entity.review.domain.ReviewedTitle
import com.gnoemes.shikimori.entity.review.domain.TitleReviews
import io.reactivex.Maybe
import io.reactivex.Single
import org.joda.time.DateTime

interface ReviewRepository {

    /**
     * The review [id] in the site's list of its author's reviews; [dateCreated]: its topic's, by which it is found there. Empty
     * when it is not in the list. An 18+ profile that the site does not show to this user is a `CensoredPageException`.
     */
    fun getCard(id: Long, authorNickname: String, dateCreated: DateTime): Maybe<ReviewCard>

    /**
     * A page of the site's list of a title's reviews, newest first, without those whose topics the user ignores. [titleUrl]: the
     * title's own page, as the api gives it. [opinion]: null for all of them. [isCensored]: what the first page said ([TitleReviews]).
     * An 18+ title that the site does not show to this user is a `CensoredPageException`.
     */
    fun getTitleReviews(titleUrl: String, opinion: ReviewOpinion?, page: Int, isCensored: Boolean): Single<TitleReviews>

    /** Gives the review's id. The server takes one review of a [title] from a user. */
    fun create(title: ReviewedTitle, opinion: ReviewOpinion, body: String): Single<WriteResult<Long>>

    /** [opinion]: null leaves the review its own. */
    fun update(review: OwnReview, opinion: ReviewOpinion?, body: String): Single<WriteResult<Long>>
}
