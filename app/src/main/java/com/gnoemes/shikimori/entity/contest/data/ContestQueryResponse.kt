package com.gnoemes.shikimori.entity.contest.data

import com.gnoemes.shikimori.entity.contest.domain.ContestState
import com.google.gson.annotations.SerializedName

/** The answer to the GraphQL query `contests`. */
data class ContestQueryResponse(
        @field:SerializedName("data") val data: ContestQueryData?
)

data class ContestQueryData(
        @field:SerializedName("contests") val contests: List<ContestResponse>?
)

data class ContestResponse(
        @field:SerializedName("id") val id: Long,
        @field:SerializedName("name") val name: String,
        @field:SerializedName("state") val state: ContestState?,
        //«2026-10-04»
        @field:SerializedName("startedOn") val startedOn: String?
)
