package com.gnoemes.shikimori.data.repository.tierlist

import com.gnoemes.shikimori.entity.topic.domain.TierlistCard
import io.reactivex.Single

interface TierlistRepository {

    /** A page of the site's forum «Тирлисты», by the ids of the tierlists' topics; empty past the last page. */
    fun getCards(page: Int): Single<Map<Long, TierlistCard>>
}
