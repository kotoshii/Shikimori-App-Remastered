package com.gnoemes.shikimori.entity.review.presentation

import com.gnoemes.shikimori.entity.common.presentation.SkeletonItem
import com.gnoemes.shikimori.entity.common.presentation.richtext.Inline
import com.gnoemes.shikimori.entity.rates.domain.RateStatus
import com.gnoemes.shikimori.entity.review.domain.ReviewCard
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardAuthor

/** A review in the list of a title's reviews: the design system's ReviewCard. */
data class ReviewCardViewModel(
        val review: ReviewCard,
        val topicId: Long,
        val author: TopicCardAuthor,
        val createdDate: String,
        /** What the author gave the title in their list: 1 to 10. */
        val score: Int?,
        /** Null when the title is not in their list; [statusName] says so too. */
        val status: RateStatus?,
        val statusName: String,
        /** The start of the text, only words (`RichText.excerpt`). */
        val text: List<Inline>,
        val commentsCount: Int,
        /** The user has written it. */
        val isOwn: Boolean,
        /** The server was asked to delete it: the card stays, faded, until the answer. */
        val isBeingDeleted: Boolean = false
)

/** Its grey card; not [isLoading]: it stands still, in a tab that the user has not opened and that loads nothing yet. */
data class ReviewSkeleton(val index: Int, val isLoading: Boolean) : SkeletonItem
