package com.gnoemes.shikimori.entity.contest.domain

import org.joda.time.LocalDate

data class Contest(
        val id: Long,
        val name: String,
        /** Null for a state the app does not know. */
        val state: ContestState?,
        val startedOn: LocalDate?
) {

    /** Whether the site's home page shows it on [today]. */
    fun isCurrent(today: LocalDate): Boolean = when (state) {
        ContestState.PROPOSING -> true
        //the state can come before the day
        ContestState.STARTED -> startedOn != null && !startedOn.isAfter(today)
        else -> false
    }
}
