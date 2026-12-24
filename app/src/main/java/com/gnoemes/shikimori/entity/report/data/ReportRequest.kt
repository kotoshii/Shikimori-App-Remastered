package com.gnoemes.shikimori.entity.report.data

import com.google.gson.annotations.SerializedName

/** `POST /api/v2/abuse_requests/…`: one of the two ids; what is null is not sent. */
data class ReportRequest(
        @field:SerializedName("comment_id") val commentId: Long?,
        @field:SerializedName("topic_id") val topicId: Long?,
        @field:SerializedName("reason") val reason: String?
)
