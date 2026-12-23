package com.gnoemes.shikimori.entity.comment.data

import com.gnoemes.shikimori.entity.comment.domain.CommentableType
import com.google.gson.annotations.SerializedName

/** `POST /api/comments`: `{"comment": {...}}`. */
data class CommentCreateRequest(
        @field:SerializedName("comment") val comment: CommentCreateBody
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
