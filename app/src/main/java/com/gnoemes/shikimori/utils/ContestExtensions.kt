package com.gnoemes.shikimori.utils

import android.content.Context
import androidx.annotation.StringRes
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.contest.domain.Contest
import com.gnoemes.shikimori.entity.contest.domain.ContestGroup
import com.gnoemes.shikimori.entity.contest.domain.ContestMemberType
import com.gnoemes.shikimori.entity.contest.domain.ContestRoundState
import com.gnoemes.shikimori.entity.contest.domain.ContestSystem
import com.gnoemes.shikimori.entity.contest.presentation.ContestSitePage
import org.joda.time.LocalDate

@get:StringRes
val ContestGroup.nameRes: Int
    get() = when (this) {
        ContestGroup.RUNNING -> R.string.contest_group_running
        ContestGroup.SCHEDULED -> R.string.contest_group_scheduled
        ContestGroup.PROPOSING -> R.string.contest_group_proposing
        ContestGroup.DRAFT -> R.string.contest_group_draft
        ContestGroup.FINISHED -> R.string.contest_group_finished
    }

@get:StringRes
val ContestMemberType.nameRes: Int
    get() = when (this) {
        ContestMemberType.ANIME -> R.string.common_anime
        ContestMemberType.CHARACTER -> R.string.common_characters
    }

/** The state in the site's words, for a contest's page; the site shows the users no page of a draft. */
val ContestGroup.tag: TopicTag?
    get() = when (this) {
        ContestGroup.RUNNING -> TopicTag(R.string.contest_tag_running, R.color.online)
        ContestGroup.SCHEDULED -> TopicTag(R.string.contest_tag_scheduled, R.color.contest_to_come)
        ContestGroup.PROPOSING -> TopicTag(R.string.contest_tag_proposing, R.color.contest_to_come)
        ContestGroup.DRAFT -> null
        ContestGroup.FINISHED -> TopicTag(R.string.contest_tag_finished, R.color.contest_finished)
    }

@get:StringRes
val ContestSystem.nameRes: Int
    get() = when (this) {
        ContestSystem.SWISS -> R.string.contest_swiss
        ContestSystem.DOUBLE_ELIMINATION -> R.string.contest_double_elimination
        ContestSystem.PLAY_OFF -> R.string.contest_play_off
    }

/** A state that the app does not know is one of the votes being counted. */
@get:StringRes
val ContestRoundState?.nameRes: Int
    get() = when (this) {
        ContestRoundState.CREATED -> R.string.contest_round_created
        ContestRoundState.FINISHED -> R.string.contest_round_finished
        ContestRoundState.STARTED, null -> R.string.contest_round_started
    }

@get:StringRes
val ContestSitePage.nameRes: Int
    get() = when (this) {
        ContestSitePage.GRID -> R.string.contest_grid
        ContestSitePage.CANDIDATES -> R.string.contest_candidates
    }

/** «04.10.2026 – 20.10.2026», «с 04.10.2026» while it goes on, «старт 01.11.2026» before that. */
fun Contest.datesLabel(context: Context, group: ContestGroup?): String? {
    val start = startedOn?.contestDate() ?: return null
    return when (group) {
        ContestGroup.RUNNING -> context.getString(R.string.contest_since, start)
        ContestGroup.SCHEDULED, ContestGroup.PROPOSING, ContestGroup.DRAFT -> context.getString(R.string.contest_starts, start)
        ContestGroup.FINISHED, null -> finishedOn?.let { context.getString(R.string.contest_dates, start, it.contestDate()) } ?: start
    }
}

/** «04.10 – 05.10.2026»; the year stands twice only when there are two. */
fun ClosedRange<LocalDate>.contestDates(): String = when {
    start == endInclusive -> start.contestDate()
    start.year == endInclusive.year -> "${start.toString("dd.MM")} – ${endInclusive.contestDate()}"
    else -> "${start.contestDate()} – ${endInclusive.contestDate()}"
}

private fun LocalDate.contestDate(): String = toString("dd.MM.yyyy")
