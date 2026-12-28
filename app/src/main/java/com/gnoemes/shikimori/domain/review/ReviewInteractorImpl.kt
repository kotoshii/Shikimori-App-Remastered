package com.gnoemes.shikimori.domain.review

import com.gnoemes.shikimori.data.repository.review.ReviewRepository
import com.gnoemes.shikimori.entity.review.domain.ReviewCard
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.entity.review.domain.TitleReviews
import com.gnoemes.shikimori.utils.applyErrorHandlerAndSchedulers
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
}
