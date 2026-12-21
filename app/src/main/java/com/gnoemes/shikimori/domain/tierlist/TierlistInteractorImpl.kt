package com.gnoemes.shikimori.domain.tierlist

import com.gnoemes.shikimori.data.repository.tierlist.TierlistRepository
import com.gnoemes.shikimori.entity.topic.domain.TierlistCard
import com.gnoemes.shikimori.utils.applyErrorHandlerAndSchedulers
import io.reactivex.Single
import javax.inject.Inject

class TierlistInteractorImpl @Inject constructor(
        private val repository: TierlistRepository
) : TierlistInteractor {

    override fun getCards(page: Int): Single<Map<Long, TierlistCard>> =
            repository.getCards(page)
                    .applyErrorHandlerAndSchedulers()
}
