package com.gnoemes.shikimori.domain.tierlist

import com.gnoemes.shikimori.data.repository.tierlist.TierlistRepository
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.tierlist.domain.Tierlist
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistEntry
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistFillers
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistPreview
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

    override fun getTierlists(query: Map<String, String>, page: Int): Single<Page<TierlistPreview>> =
            repository.getTierlists(query, page)
                    .applyErrorHandlerAndSchedulers()

    override fun getTierlist(id: Long, userId: Long?, isCensored: Boolean): Single<Tierlist> =
            repository.getTierlist(id, userId, isCensored)
                    .applyErrorHandlerAndSchedulers()

    override fun getFillers(id: Long, page: Int, isCensored: Boolean): Single<TierlistFillers> =
            repository.getFillers(id, page, isCensored)
                    .applyErrorHandlerAndSchedulers()

    override fun getEntries(type: Type, ids: List<Long>): Single<Map<Long, TierlistEntry>> =
            repository.getEntries(type, ids)
                    .applyErrorHandlerAndSchedulers()
}
