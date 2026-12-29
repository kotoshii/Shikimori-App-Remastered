package com.gnoemes.shikimori.entity.review.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/** Opens the form of a change of a review. */
@Parcelize
data class EditReviewNavigationData(
        val review: OwnReview,
        /** The title's. */
        val name: String,
        /** What the review has now: the api does not say it. Null when it is not known. */
        val opinion: ReviewOpinion?
) : Parcelable
