package com.gnoemes.shikimori.entity.common.data.graphql

import com.google.gson.annotations.SerializedName

/** Names and posters of many entries of one kind; the keys are the query's own names for its parts. */
data class EntryQueryResponse(
        @field:SerializedName("data") val data: Map<String, List<EntryResponse>>?
)

/** Has only what its part of the query asked for. */
data class EntryResponse(
        @field:SerializedName("id") val id: Long,
        @field:SerializedName("name") val name: String?,
        @field:SerializedName("russian") val nameRu: String?,
        @field:SerializedName("poster") val poster: PosterResponse?
)
