package com.gnoemes.shikimori.data.repository.tierlist

import com.gnoemes.shikimori.data.network.SiteApi
import com.gnoemes.shikimori.data.repository.tierlist.converter.TierlistCardsConverter
import com.gnoemes.shikimori.entity.topic.domain.TierlistCard
import io.reactivex.Single
import javax.inject.Inject

class TierlistRepositoryImpl @Inject constructor(
        private val api: SiteApi,
        private val cardsConverter: TierlistCardsConverter
) : TierlistRepository {

    override fun getCards(page: Int): Single<Map<Long, TierlistCard>> =
            api.getForumTierlists(page).map { cardsConverter.convert(it.content) }
}
