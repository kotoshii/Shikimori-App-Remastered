package com.gnoemes.shikimori.domain.contest

import com.gnoemes.shikimori.data.repository.contest.ContestRepository
import com.gnoemes.shikimori.entity.common.domain.NamedEntry
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.contest.domain.Contest
import com.gnoemes.shikimori.entity.contest.domain.ContestDetails
import com.gnoemes.shikimori.utils.applyErrorHandlerAndSchedulers
import io.reactivex.Single
import javax.inject.Inject

class ContestInteractorImpl @Inject constructor(
        private val repository: ContestRepository
) : ContestInteractor {

    override fun getContests(page: Int): Single<Page<Contest>> =
            repository.getContests(page)
                    .applyErrorHandlerAndSchedulers()

    override fun getContest(id: Long): Single<ContestDetails> =
            repository.getContest(id)
                    .applyErrorHandlerAndSchedulers()

    override fun getMembers(contest: ContestDetails): Single<Map<Long, NamedEntry>> =
            repository.getMembers(contest)
                    .applyErrorHandlerAndSchedulers()
}
