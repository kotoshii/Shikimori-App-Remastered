package com.gnoemes.shikimori.presentation.presenter.contest.converter

import com.gnoemes.shikimori.entity.contest.domain.Contest
import com.gnoemes.shikimori.entity.contest.domain.ContestGroup
import com.gnoemes.shikimori.entity.contest.presentation.ContestDraftRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestGroupRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestRow
import org.joda.time.LocalDate
import javax.inject.Inject

/** The contests under the names of their groups. The api has them in the groups' order already, page after page. */
class ContestRowsConverter @Inject constructor() {

    fun convert(contests: List<Contest>, today: LocalDate): List<Any> {
        val rows = mutableListOf<Any>()
        var last: ContestGroup? = null
        contests.forEach { contest ->
            val group = contest.group(today)
            if (group != null && group != last) rows += ContestGroupRow(group)
            rows += if (group == ContestGroup.DRAFT) ContestDraftRow(contest.id, contest.name) else ContestRow(contest, group)
            last = group
        }
        return rows
    }
}
