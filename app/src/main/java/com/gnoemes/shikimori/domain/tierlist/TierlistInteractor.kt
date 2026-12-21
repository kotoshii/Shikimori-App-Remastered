package com.gnoemes.shikimori.domain.tierlist

import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.tierlist.domain.Tierlist
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistEntry
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistFillers
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistPreview
import com.gnoemes.shikimori.entity.topic.domain.TierlistCard
import io.reactivex.Single

interface TierlistInteractor {

    /** The names and the votes of a page of the forum «Тирлисты», by the ids of the topics; empty past the last page. */
    fun getCards(page: Int): Single<Map<Long, TierlistCard>>

    /**
     * A page of the site's list of all tierlists. [query]: `SearchQueryBuilder.createTierlistsQuery`. The 18+ ones, and the
     * filter by what the user has filled, need the user's login on the site.
     */
    fun getTierlists(query: Map<String, String>, page: Int): Single<Page<TierlistPreview>>

    /**
     * A tierlist with the board of the user [userId]; null for its own page, with an empty board. An 18+ one that the site
     * does not show is a `CensoredPageException`; [isCensored]: it is known to be 18+.
     */
    fun getTierlist(id: Long, userId: Long?, isCensored: Boolean): Single<Tierlist>

    /** A page of all those who have filled it. Past the last page the site gives the last one again. */
    fun getFillers(id: Long, page: Int, isCensored: Boolean): Single<TierlistFillers>

    /** What the ids in a tierlist stand for. One that the api does not know is missing. */
    fun getEntries(type: Type, ids: List<Long>): Single<Map<Long, TierlistEntry>>
}
