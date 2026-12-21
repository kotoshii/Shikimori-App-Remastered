package com.gnoemes.shikimori.domain.tierlist

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.tierlist.domain.Tierlist
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistEntry
import com.gnoemes.shikimori.entity.topic.domain.TierlistCard
import io.reactivex.Single

interface TierlistInteractor {

    /** The names and the votes of a page of the forum «Тирлисты», by the ids of the topics; empty past the last page. */
    fun getCards(page: Int): Single<Map<Long, TierlistCard>>

    /**
     * A tierlist with the board of the user [userId]. An 18+ one that the site does not show is a `CensoredPageException`;
     * [isCensored]: it is known to be 18+.
     */
    fun getTierlist(id: Long, userId: Long, isCensored: Boolean): Single<Tierlist>

    /** What the ids in a tierlist stand for. One that the api does not know is missing. */
    fun getEntries(type: Type, ids: List<Long>): Single<Map<Long, TierlistEntry>>
}
