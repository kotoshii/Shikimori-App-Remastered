package com.gnoemes.shikimori.domain.contest

import com.gnoemes.shikimori.entity.common.domain.NamedEntry
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.contest.domain.Contest
import com.gnoemes.shikimori.entity.contest.domain.ContestDetails
import io.reactivex.Single

interface ContestInteractor {

    /** A page of all the contests, in the order of the site's groups. */
    fun getContests(page: Int): Single<Page<Contest>>

    fun getContest(id: Long): Single<ContestDetails>

    /** The names and posters of all who take part, by their ids. One that was deleted from the site is missing. */
    fun getMembers(contest: ContestDetails): Single<Map<Long, NamedEntry>>
}
