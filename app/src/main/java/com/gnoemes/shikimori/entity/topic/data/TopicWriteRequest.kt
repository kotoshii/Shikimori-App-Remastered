package com.gnoemes.shikimori.entity.topic.data

import com.gnoemes.shikimori.entity.common.domain.Type
import com.google.gson.annotations.SerializedName

/** `POST /api/topics`: `{"topic": {...}}`. */
data class TopicCreateRequest(
        @field:SerializedName("topic") val topic: TopicCreateBody
)

/** A topic with no link has neither of the two last fields: Gson leaves out what is null. */
data class TopicCreateBody(
        @field:SerializedName("title") val title: String,
        @field:SerializedName("body") val body: String,
        @field:SerializedName("forum_id") val forumId: Long,
        @field:SerializedName("user_id") val userId: Long,
        //the only kind that the api makes (API_COVERAGE.md §5.2)
        @field:SerializedName("type") val type: String,
        @field:SerializedName("linked_id") val linkedId: Long?,
        @field:SerializedName("linked_type") val linkedType: Type?
)
