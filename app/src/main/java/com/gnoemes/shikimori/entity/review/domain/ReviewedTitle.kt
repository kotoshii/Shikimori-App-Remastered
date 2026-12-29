package com.gnoemes.shikimori.entity.review.domain

import com.gnoemes.shikimori.entity.common.domain.Type

/** What a review is of: an anime, a manga or a ranobe. A user has one review of each. */
data class ReviewedTitle(val type: Type, val id: Long)
