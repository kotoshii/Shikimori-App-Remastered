package com.gnoemes.shikimori.presentation.presenter.contest.converter

import com.gnoemes.shikimori.entity.contest.domain.Contest
import com.gnoemes.shikimori.entity.contest.domain.ContestGroup
import com.gnoemes.shikimori.entity.contest.domain.ContestMemberType
import com.gnoemes.shikimori.entity.contest.domain.ContestState
import com.gnoemes.shikimori.entity.contest.domain.ContestSystem
import com.gnoemes.shikimori.entity.contest.presentation.ContestDraftRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestGroupRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestRow
import org.joda.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class ContestRowsConverterTest {

    private val today = LocalDate(2026, 10, 4)

    private val converter = ContestRowsConverter()

    private fun contest(id: Long, state: ContestState?, startedOn: LocalDate? = today) =
            Contest(id, "Турнир $id", state, startedOn, finishedOn = null, system = ContestSystem.SWISS, memberType = ContestMemberType.ANIME)

    @Test
    fun `each group is named once, over its first contest`() {
        val running = contest(7, ContestState.STARTED)
        val scheduled = contest(6, ContestState.STARTED, today.plusDays(1))
        val proposing = contest(5, ContestState.PROPOSING, today.plusDays(9))
        val finished = listOf(contest(3, ContestState.FINISHED), contest(2, ContestState.FINISHED))

        assertEquals(
                listOf(
                        ContestGroupRow(ContestGroup.RUNNING), ContestRow(running, ContestGroup.RUNNING),
                        ContestGroupRow(ContestGroup.SCHEDULED), ContestRow(scheduled, ContestGroup.SCHEDULED),
                        ContestGroupRow(ContestGroup.PROPOSING), ContestRow(proposing, ContestGroup.PROPOSING),
                        ContestGroupRow(ContestGroup.DRAFT), ContestDraftRow(4, "Турнир 4"),
                        ContestGroupRow(ContestGroup.FINISHED), ContestRow(finished[0], ContestGroup.FINISHED), ContestRow(finished[1], ContestGroup.FINISHED)
                ),
                converter.convert(listOf(running, scheduled, proposing, contest(4, ContestState.CREATED)) + finished, today)
        )
    }

    @Test
    fun `a contest of an unknown state has no group over it`() {
        val unknown = contest(1, null)

        assertEquals(listOf(ContestRow(unknown, null)), converter.convert(listOf(unknown), today))
    }
}
