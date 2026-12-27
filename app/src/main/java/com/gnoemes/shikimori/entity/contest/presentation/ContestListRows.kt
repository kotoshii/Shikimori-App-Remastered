package com.gnoemes.shikimori.entity.contest.presentation

import com.gnoemes.shikimori.entity.common.presentation.SkeletonItem
import com.gnoemes.shikimori.entity.contest.domain.Contest
import com.gnoemes.shikimori.entity.contest.domain.ContestGroup

/** The top of the list: the forum's topic where the themes of the next contests are chosen. */
data object ContestProposalsRow

/** The name of a group, over its first contest. */
data class ContestGroupRow(val group: ContestGroup)

data class ContestRow(
        val contest: Contest,
        /** Null for a state the app does not know. */
        val group: ContestGroup?
)

/** A draft: it has no page, so a tap on it does nothing. */
data class ContestDraftRow(val id: Long, val name: String)

object ContestGroupSkeleton : SkeletonItem

object ContestSkeleton : SkeletonItem
