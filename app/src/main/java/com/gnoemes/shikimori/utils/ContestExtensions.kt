package com.gnoemes.shikimori.utils

import android.content.Context
import androidx.annotation.StringRes
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.contest.domain.Contest
import com.gnoemes.shikimori.entity.contest.domain.ContestGroup
import com.gnoemes.shikimori.entity.contest.domain.ContestMemberType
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

/** «04.10.2026 – 20.10.2026», «с 04.10.2026» while it goes on, «старт 01.11.2026» before that. */
fun Contest.datesLabel(context: Context, group: ContestGroup?): String? {
    val start = startedOn?.contestDate() ?: return null
    return when (group) {
        ContestGroup.RUNNING -> context.getString(R.string.contest_since, start)
        ContestGroup.SCHEDULED, ContestGroup.PROPOSING, ContestGroup.DRAFT -> context.getString(R.string.contest_starts, start)
        ContestGroup.FINISHED, null -> finishedOn?.let { context.getString(R.string.contest_dates, start, it.contestDate()) } ?: start
    }
}

private fun LocalDate.contestDate(): String = toString("dd.MM.yyyy")
