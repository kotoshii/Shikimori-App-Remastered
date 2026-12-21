package com.gnoemes.shikimori.domain.tierlist

import com.gnoemes.shikimori.entity.topic.domain.TierlistCard
import io.reactivex.Single

interface TierlistInteractor {

    /** The names and the votes of a page of the forum «Тирлисты», by the ids of the topics; empty past the last page. */
    fun getCards(page: Int): Single<Map<Long, TierlistCard>>
}
