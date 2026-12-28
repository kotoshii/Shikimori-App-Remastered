package com.gnoemes.shikimori.entity.comment.data

import com.gnoemes.shikimori.entity.comment.domain.CommentableType
import com.google.gson.annotations.SerializedName

/**
 * `POST /api/comments`: `{"comment": {...}}`. [isBroadcast]: a club's admin posts it in the club's topic, and every member gets it as a
 * private message too; null, which leaves the field out, for any other comment.
 */
data class CommentCreateRequest(
        @field:SerializedName("comment") val comment: CommentCreateBody,
        @field:SerializedName("broadcast") val isBroadcast: Boolean? = null
)

data class CommentCreateBody(
        @field:SerializedName("body") val body: String,
        @field:SerializedName("commentable_id") val commentableId: Long,
        @field:SerializedName("commentable_type") val commentableType: CommentableType,
        @field:SerializedName("is_offtopic") val isOfftopic: Boolean
)

/** `PATCH /api/comments/:id`: the text only; an edit does not change the off-topic mark. */
data class CommentUpdateRequest(
        @field:SerializedName("comment") val comment: CommentUpdateBody
)

data class CommentUpdateBody(
        @field:SerializedName("body") val body: String
)
