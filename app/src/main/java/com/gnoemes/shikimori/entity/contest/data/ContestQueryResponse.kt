package com.gnoemes.shikimori.entity.contest.data

import com.gnoemes.shikimori.entity.contest.domain.ContestMemberType
import com.gnoemes.shikimori.entity.contest.domain.ContestState
import com.gnoemes.shikimori.entity.contest.domain.ContestSystem
import com.google.gson.annotations.SerializedName

/** The answer to the GraphQL query `contests`; the keys are the query's own names for its parts, `contests` for one without a name. */
data class ContestQueryResponse(
        @field:SerializedName("data") val data: Map<String, List<ContestResponse>>?
)

data class ContestResponse(
        @field:SerializedName("id") val id: Long,
        @field:SerializedName("name") val name: String,
        @field:SerializedName("state") val state: ContestState?,
        @field:SerializedName("strategyType") val system: ContestSystem?,
        @field:SerializedName("memberType") val memberType: ContestMemberType?,
        //«2026-10-04»
        @field:SerializedName("startedOn") val startedOn: String?,
        @field:SerializedName("finishedOn") val finishedOn: String?
)
