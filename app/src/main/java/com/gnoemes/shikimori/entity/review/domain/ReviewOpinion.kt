package com.gnoemes.shikimori.entity.review.domain

import com.google.gson.annotations.SerializedName

/** [key]: the site's own name for it, in its addresses, its HTML and the api. */
enum class ReviewOpinion(val key: String) {
    @field:SerializedName("positive") POSITIVE("positive"),
    @field:SerializedName("neutral") NEUTRAL("neutral"),
    @field:SerializedName("negative") NEGATIVE("negative")
}
