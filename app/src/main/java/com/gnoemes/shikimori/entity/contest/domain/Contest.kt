package com.gnoemes.shikimori.entity.contest.domain

import org.joda.time.LocalDate

data class Contest(
        val id: Long,
        val name: String,
        /** Null for a state the app does not know. */
        val state: ContestState?,
        val startedOn: LocalDate?,
        /** Null until it ends. */
        val finishedOn: LocalDate?,
        /** Null for a system the app does not know. */
        val system: ContestSystem?,
        val memberType: ContestMemberType?
) {

    /** Whether the site's home page shows it on [today]. */
    fun isCurrent(today: LocalDate): Boolean = when (state) {
        ContestState.PROPOSING -> true
        //the state can come before the day
        ContestState.STARTED -> startedOn != null && !startedOn.isAfter(today)
        else -> false
    }

    /** Where the list of contests has it on [today]; null for a state the app does not know. */
    fun group(today: LocalDate): ContestGroup? = when (state) {
        ContestState.STARTED -> if (startedOn != null && startedOn.isAfter(today)) ContestGroup.SCHEDULED else ContestGroup.RUNNING
        ContestState.PROPOSING -> ContestGroup.PROPOSING
        ContestState.CREATED -> ContestGroup.DRAFT
        ContestState.FINISHED -> ContestGroup.FINISHED
        null -> null
    }
}
