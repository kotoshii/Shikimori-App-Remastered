package com.gnoemes.shikimori.data.repository.contest

import com.gnoemes.shikimori.entity.common.domain.NamedEntry
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.contest.domain.Contest
import com.gnoemes.shikimori.entity.contest.domain.ContestDetails
import io.reactivex.Single

interface ContestRepository {

    /** The contests that go on now ([Contest.isCurrent]). Most of the time there is none, sometimes one. */
    fun getCurrent(): Single<List<Contest>>

    /** Every contest: those that go on now first, then the drafts and the finished ones, the newest first. */
    fun getContests(page: Int): Single<Page<Contest>>

    fun getContest(id: Long): Single<ContestDetails>

    /** The names and posters of all who take part, by their ids. One that was deleted from the site is missing. */
    fun getMembers(contest: ContestDetails): Single<Map<Long, NamedEntry>>
}
