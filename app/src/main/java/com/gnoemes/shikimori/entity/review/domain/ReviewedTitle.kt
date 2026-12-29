package com.gnoemes.shikimori.entity.review.domain

import android.os.Parcelable
import com.gnoemes.shikimori.entity.common.domain.Type
import kotlinx.parcelize.Parcelize

/** What a review is of: an anime, a manga or a ranobe. A user has one review of each. */
@Parcelize
data class ReviewedTitle(val type: Type, val id: Long) : Parcelable
