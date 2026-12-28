package com.gnoemes.shikimori.entity.review.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import org.joda.time.DateTime

/** A review in one of the site's lists. The api has neither its opinion nor its votes. */
@Parcelize
data class ReviewCard(
        val id: Long,
        val opinion: ReviewOpinion,
        val votesFor: Int,
        val votesAgainst: Int,
        val dateCreated: DateTime
) : Parcelable
