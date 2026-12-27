package com.gnoemes.shikimori.entity.contest.data

import com.gnoemes.shikimori.entity.contest.domain.ContestMatchState
import com.gnoemes.shikimori.entity.contest.domain.ContestMemberType
import com.gnoemes.shikimori.entity.contest.domain.ContestRoundState
import com.gnoemes.shikimori.entity.contest.domain.ContestState
import com.gnoemes.shikimori.entity.contest.domain.ContestSystem
import com.google.gson.annotations.SerializedName

/** The answer to the GraphQL query `contests`; the keys are the query's own names for its parts, `contests` for one without a name. */
data class ContestQueryResponse(
        @field:SerializedName("data") val data: Map<String, List<ContestResponse>>?
)

/** Has only what its query asked for. */
data class ContestResponse(
        @field:SerializedName("id") val id: Long,
        @field:SerializedName("name") val name: String,
        @field:SerializedName("state") val state: ContestState?,
        @field:SerializedName("strategyType") val system: ContestSystem?,
        @field:SerializedName("memberType") val memberType: ContestMemberType?,
        //«2026-10-04»
        @field:SerializedName("startedOn") val startedOn: String?,
        @field:SerializedName("finishedOn") val finishedOn: String?,
        @field:SerializedName("matchDuration") val matchDuration: Int?,
        @field:SerializedName("matchesInterval") val matchesInterval: Int?,
        @field:SerializedName("matchesPerRound") val matchesPerRound: Int?,
        @field:SerializedName("descriptionHtml") val descriptionHtml: String?,
        @field:SerializedName("rounds") val rounds: List<ContestRoundResponse>?
)

data class ContestRoundResponse(
        @field:SerializedName("id") val id: Long,
        @field:SerializedName("number") val number: Int,
        //«Раунд № 2a»
        @field:SerializedName("name") val name: String,
        @field:SerializedName("isAdditional") val isAdditional: Boolean,
        @field:SerializedName("state") val state: ContestRoundState?,
        @field:SerializedName("matches") val matches: List<ContestMatchResponse>
)

data class ContestMatchResponse(
        @field:SerializedName("id") val id: Long,
        @field:SerializedName("state") val state: ContestMatchState?,
        //both are null until the round's pairs are drawn, one when there is no opponent
        @field:SerializedName("leftId") val leftId: Long?,
        @field:SerializedName("rightId") val rightId: Long?,
        //null until the match ends
        @field:SerializedName("leftVotes") val leftVotes: Int?,
        @field:SerializedName("rightVotes") val rightVotes: Int?,
        //null for a draw too
        @field:SerializedName("winnerId") val winnerId: Long?
)
