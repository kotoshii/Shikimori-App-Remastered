package com.gnoemes.shikimori.domain.review

import com.gnoemes.shikimori.data.repository.review.ReviewRepository
import com.gnoemes.shikimori.entity.review.domain.ReviewCard
import com.gnoemes.shikimori.utils.applyErrorHandlerAndSchedulers
import io.reactivex.Maybe
import org.joda.time.DateTime
import javax.inject.Inject

class ReviewInteractorImpl @Inject constructor(
        private val repository: ReviewRepository
) : ReviewInteractor {

    override fun getCard(id: Long, authorNickname: String, dateCreated: DateTime): Maybe<ReviewCard> =
            repository.getCard(id, authorNickname, dateCreated)
                    .applyErrorHandlerAndSchedulers()
}
