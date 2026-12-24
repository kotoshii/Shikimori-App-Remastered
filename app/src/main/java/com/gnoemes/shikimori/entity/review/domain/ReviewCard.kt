package com.gnoemes.shikimori.entity.review.domain

import org.joda.time.DateTime

/** A review in one of the site's lists. The api has neither its opinion nor its votes. */
data class ReviewCard(
        val id: Long,
        val opinion: ReviewOpinion,
        val votesFor: Int,
        val votesAgainst: Int,
        val dateCreated: DateTime
)
