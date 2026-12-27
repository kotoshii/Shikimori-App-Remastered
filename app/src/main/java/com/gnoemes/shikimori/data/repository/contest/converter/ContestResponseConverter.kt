package com.gnoemes.shikimori.data.repository.contest.converter

import com.gnoemes.shikimori.entity.contest.data.ContestResponse
import com.gnoemes.shikimori.entity.contest.domain.Contest
import org.joda.time.LocalDate
import javax.inject.Inject

class ContestResponseConverter @Inject constructor() {

    fun convert(it: ContestResponse) = Contest(
            it.id,
            it.name,
            it.state,
            it.startedOn?.let(LocalDate::parse),
            it.finishedOn?.let(LocalDate::parse),
            it.system,
            it.memberType
    )
}
