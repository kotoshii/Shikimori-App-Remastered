package com.gnoemes.shikimori.domain.contest

import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.contest.domain.Contest
import io.reactivex.Single

interface ContestInteractor {

    /** A page of all the contests, in the order of the site's groups. */
    fun getContests(page: Int): Single<Page<Contest>>
}
