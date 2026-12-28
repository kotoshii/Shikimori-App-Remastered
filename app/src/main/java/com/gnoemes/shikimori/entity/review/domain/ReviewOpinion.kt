package com.gnoemes.shikimori.entity.review.domain

/** [key]: the site's own name for it, in its addresses and its HTML. */
enum class ReviewOpinion(val key: String) {
    POSITIVE("positive"),
    NEUTRAL("neutral"),
    NEGATIVE("negative")
}
