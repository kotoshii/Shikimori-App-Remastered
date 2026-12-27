package com.gnoemes.shikimori.entity.contest.presentation

import androidx.annotation.StringRes
import com.gnoemes.shikimori.entity.anime.domain.AnimeType
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.contest.domain.Contest
import com.gnoemes.shikimori.entity.contest.domain.ContestGroup
import com.gnoemes.shikimori.entity.contest.domain.ContestOutcome
import com.gnoemes.shikimori.entity.contest.domain.ContestRoundState
import org.joda.time.LocalDate

/*
 * The rows of a contest's page (ContestAdapter), next to the shared ones of a page made as one list.
 */

/** The page until it loads: its head, then the standings or the matches. */
object ContestHeadSkeletonRow
object ContestStandingsSkeletonRow
object ContestRoundSkeletonRow

/** The name, the facts and the buttons. */
data class ContestHeadRow(
        val contest: Contest,
        val group: ContestGroup?,
        /** The key of the round that is voted on now. */
        val currentRound: String?,
        /** The number of the last round. */
        val lastRound: Int?,
        val membersCount: Int,
        val roundsCount: Int,
        val discussion: ContestDiscussion?,
        val sitePage: ContestSitePage?
)

/** A page of the site that the app does not have. */
enum class ContestSitePage {
    /** The bracket of the winners and the losers. */
    GRID,
    /** Where the users suggest who takes part. */
    CANDIDATES
}

/** «Итоги» and the rounds. */
data class ContestTabsRow(val tabs: List<ContestTabViewModel>)

data class ContestTabViewModel(
        val tab: ContestTab,
        val isChosen: Boolean,
        /** The round that is voted on now. */
        val isCurrent: Boolean,
        /** The standings are final. */
        val isFinal: Boolean
)

/** How the standings are counted. [afterRound]: they are not final, and this round was the last one in them. */
data class ContestNoteRow(val afterRound: String?)

/** A member's place in the standings. */
data class ContestPlaceRow(
        val place: Int,
        /** How many places up since the round before, below zero when down; 0 also when it is not shown. */
        val move: Int,
        val id: Long,
        val type: Type,
        /** Null when the api does not know the member. */
        val name: String?,
        val posterUrl: String?,
        val votes: Int,
        val studio: String?,
        val points: Double
)

/** A round's name and state over its matches. */
data class ContestRoundRow(
        val name: String,
        /** Null when they are not known. */
        val dates: ClosedRange<LocalDate>?,
        val state: ContestRoundState?,
        /** What shows under it; null when there are only the matches. */
        val part: ContestRoundPart?
)

data class ContestMatchRow(
        val id: Long,
        /** Null for a member without an opponent, as [right]. */
        val left: ContestSideViewModel?,
        val right: ContestSideViewModel?
) {
    val isDraw: Boolean
        get() = left?.outcome == ContestOutcome.DRAW
}

data class ContestSideViewModel(
        val id: Long,
        val type: Type,
        /** Null when the api does not know the member. */
        val name: String?,
        val posterUrl: String?,
        /** Null until the match ends. */
        val outcome: ContestOutcome?,
        /** Null until the match ends, and without an opponent. */
        val result: ContestSideResult?,
        /** An anime's. */
        val kind: AnimeType?,
        val year: Int?,
        /** A character's, when [name] is another one. */
        val originalName: String?
)

data class ContestSideResult(val votes: Int, val percent: Int)

/** Why there are no matches; [round] is for the text: the number of the round before. */
data class ContestEmptyRow(@StringRes val text: Int, val round: String? = null)
