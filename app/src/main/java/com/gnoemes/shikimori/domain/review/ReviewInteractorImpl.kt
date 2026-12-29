package com.gnoemes.shikimori.domain.review

import com.gnoemes.shikimori.data.repository.review.ReviewRepository
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.review.domain.OwnReview
import com.gnoemes.shikimori.entity.review.domain.ReviewCard
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.entity.review.domain.ReviewedTitle
import com.gnoemes.shikimori.entity.review.domain.TitleReviews
import com.gnoemes.shikimori.utils.applyErrorHandlerAndSchedulers
import com.gnoemes.shikimori.utils.applySingleSchedulers
import io.reactivex.Maybe
import io.reactivex.Single
import org.joda.time.DateTime
import javax.inject.Inject

class ReviewInteractorImpl @Inject constructor(
        private val repository: ReviewRepository
) : ReviewInteractor {

    override fun getCard(id: Long, authorNickname: String, dateCreated: DateTime): Maybe<ReviewCard> =
            repository.getCard(id, authorNickname, dateCreated)
                    .applyErrorHandlerAndSchedulers()

    override fun getTitleReviews(titleUrl: String, opinion: ReviewOpinion?, page: Int, isCensored: Boolean): Single<TitleReviews> =
            repository.getTitleReviews(titleUrl, opinion, page, isCensored)
                    .applyErrorHandlerAndSchedulers()

    //the writes fold their errors into the result, so only the threads are set here
    override fun create(title: ReviewedTitle, opinion: ReviewOpinion, body: String): Single<WriteResult<Long>> =
            repository.create(title, opinion, body)
                    .applySingleSchedulers()

    override fun update(review: OwnReview, opinion: ReviewOpinion?, body: String): Single<WriteResult<Long>> =
            repository.update(review, opinion, body)
                    .applySingleSchedulers()
}
