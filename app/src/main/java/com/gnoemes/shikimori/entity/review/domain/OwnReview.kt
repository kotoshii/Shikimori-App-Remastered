package com.gnoemes.shikimori.entity.review.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/** A review that the user has written, to be changed. */
@Parcelize
data class OwnReview(
        val id: Long,
        /** Its own page is this topic's. */
        val topicId: Long,
        /** Null when its page does not say which. */
        val title: ReviewedTitle?
) : Parcelable
