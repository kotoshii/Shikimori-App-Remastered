package com.gnoemes.shikimori.entity.contest.domain

import org.joda.time.LocalDate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContestTest {

    private val today = LocalDate(2026, 10, 4)

    private fun contest(state: ContestState?, startedOn: LocalDate?) =
            Contest(185, "Лучший аниме-фильм", state, startedOn, finishedOn = null, system = ContestSystem.SWISS, memberType = ContestMemberType.ANIME)

    @Test
    fun `a started contest is current from its first day`() {
        assertTrue(contest(ContestState.STARTED, today).isCurrent(today))
        assertTrue(contest(ContestState.STARTED, today.minusDays(10)).isCurrent(today))
        assertFalse(contest(ContestState.STARTED, today.plusDays(1)).isCurrent(today))
        assertFalse(contest(ContestState.STARTED, null).isCurrent(today))
    }

    @Test
    fun `a contest that takes suggestions is current before it starts`() {
        assertTrue(contest(ContestState.PROPOSING, today.plusDays(7)).isCurrent(today))
        assertTrue(contest(ContestState.PROPOSING, null).isCurrent(today))
    }

    //186 was a draft on 2026-12-20, past its start on 2026-11-01
    @Test
    fun `a draft, a finished contest and an unknown state are not current`() {
        assertFalse(contest(ContestState.CREATED, today.minusDays(49)).isCurrent(today))
        assertFalse(contest(ContestState.FINISHED, today.minusDays(49)).isCurrent(today))
        assertFalse(contest(null, today).isCurrent(today))
    }
}
