package com.gnoemes.shikimori.data.repository.tierlist

import com.gnoemes.shikimori.data.network.SiteApi
import com.gnoemes.shikimori.data.repository.tierlist.converter.TierlistCardsConverter
import com.gnoemes.shikimori.data.repository.user.UserRepository
import com.gnoemes.shikimori.entity.topic.domain.TierlistCard
import com.gnoemes.shikimori.utils.network.ShikimoriSiteCookies
import io.reactivex.Single
import javax.inject.Inject

class TierlistRepositoryImpl @Inject constructor(
        private val api: SiteApi,
        private val cardsConverter: TierlistCardsConverter,
        private val userRepository: UserRepository,
        private val siteCookies: ShikimoriSiteCookies
) : TierlistRepository {

    override fun getCards(page: Int): Single<Map<Long, TierlistCard>> =
            Single.defer { api.getForumTierlists(page, if (userRepository.isSignedIn()) siteCookies.header() else null) }
                    .map { cardsConverter.convert(it.content) }
}
