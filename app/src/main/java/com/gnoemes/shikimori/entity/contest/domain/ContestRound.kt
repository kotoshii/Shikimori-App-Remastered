package com.gnoemes.shikimori.entity.contest.domain

data class ContestRound(
        val id: Long,
        val number: Int,
        /** «Раунд № 2a». */
        val name: String,
        /** «2a»: the round after 2, of those who have lost once. */
        val isAdditional: Boolean,
        /** Null for a state the app does not know. */
        val state: ContestRoundState?,
        val matches: List<ContestMatch>
) {
    /** «2a», as the site's address of the round has it. */
    val key: String
        get() = if (isAdditional) "${number}a" else number.toString()
}

/** One side is null when the member there has no opponent, and both are until the round's pairs are drawn. */
data class ContestMatch(
        val id: Long,
        val left: ContestSide?,
        val right: ContestSide?
)

data class ContestSide(
        val memberId: Long,
        /** Null until the match ends. */
        val outcome: ContestOutcome?,
        /** Null until the match ends: the api keeps them back. */
        val votes: Int?,
        /** Of the match's votes. Null until the match ends, and with no opponent: the votes mean nothing then (23 : 0, 0 : 0). */
        val percent: Int?
)

/** As the site says it. The votes do not tell: a draw can have 946 : 945, and a winner as many as the loser. */
enum class ContestOutcome {
    WON,
    LOST,
    DRAW
}
