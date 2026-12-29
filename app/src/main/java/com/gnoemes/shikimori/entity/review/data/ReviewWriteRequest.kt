package com.gnoemes.shikimori.entity.review.data

import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.google.gson.annotations.SerializedName

/** A new review, or a change of one. */
data class ReviewWriteRequest(
        @field:SerializedName("review") val review: ReviewBody
)

/**
 * What is null is left out. One of the two ids is there in a new review only: the api takes [mangaId] alone, for a ranobe too, though its
 * docs know [animeId] only (live 2026-12-29). A change without an [opinion] leaves the review its own.
 */
data class ReviewBody(
        @field:SerializedName("anime_id") val animeId: Long? = null,
        @field:SerializedName("manga_id") val mangaId: Long? = null,
        @field:SerializedName("opinion") val opinion: ReviewOpinion?,
        @field:SerializedName("body") val body: String
)
