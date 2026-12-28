package com.gnoemes.shikimori.presentation.presenter.review.converter

import android.content.Context
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.review.domain.TitleReview
import com.gnoemes.shikimori.entity.review.presentation.ReviewCardViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardAuthor
import com.gnoemes.shikimori.presentation.presenter.common.converter.HtmlContentParser
import com.gnoemes.shikimori.presentation.presenter.common.converter.excerpt
import com.gnoemes.shikimori.utils.date.DateTimeConverter
import com.gnoemes.shikimori.utils.nameRes
import javax.inject.Inject

/** The cards of a title's reviews. Reads their texts' HTML: call it on a background thread. */
class ReviewCardViewModelConverter @Inject constructor(
        private val context: Context,
        private val dateTimeConverter: DateTimeConverter,
        private val parser: HtmlContentParser
) {

    /** [type]: the title's, for the names of the list statuses. [userId]: whose own reviews are marked, null for a guest. */
    fun convert(reviews: List<TitleReview>, type: Type, userId: Long?): List<ReviewCardViewModel> = reviews.map { review ->
        ReviewCardViewModel(
                review.card,
                review.topicId,
                TopicCardAuthor(review.userId, review.nickname, review.avatar),
                dateTimeConverter.convertDayMonthTime(review.card.dateCreated),
                review.score,
                review.status,
                context.getString(review.status?.nameRes(type == Type.ANIME) ?: R.string.review_list_none),
                parser.parse(review.html).excerpt(TEXT_LENGTH),
                review.commentsCount,
                isOwn = review.userId == userId
        )
    }

    private companion object {
        /** More than five lines on the widest screen. */
        const val TEXT_LENGTH = 1200
    }
}
