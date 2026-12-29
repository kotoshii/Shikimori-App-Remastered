package com.gnoemes.shikimori.entity.review.presentation

import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.google.gson.annotations.SerializedName

/** What the form of a review has in it, with the text as it was typed. */
//saved on the device as JSON (TopicDraftStore): fixed names (BUGS #21). A draft outlives an update of the app: a field added later is null in
//an older one
data class ReviewDraft(
        @field:SerializedName("opinion") val opinion: ReviewOpinion?,
        @field:SerializedName("text") val text: String
)
