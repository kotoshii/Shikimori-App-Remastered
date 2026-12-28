package com.gnoemes.shikimori.domain.club

import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.club.domain.ClubAccess
import com.gnoemes.shikimori.entity.club.domain.ClubDetails
import com.gnoemes.shikimori.entity.club.domain.ClubNumbersPage
import com.gnoemes.shikimori.entity.common.domain.ListStart
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.manga.domain.Manga
import io.reactivex.Single

interface ClubInteractor {

    /** All clubs, or those with [search] in the name. */
    fun getClubs(search: String?, page: Int): Single<Page<Club>>

    /** A page of the site's own list of the same clubs in the same order, for what the api does not say of them. */
    fun getNumbers(search: String?, page: Int): Single<ClubNumbersPage>

    /**
     * The club's own page, without what the api has apart: [getRanobe], [getLinkedClubs], its topics and its collections
     * (`TopicInteractor`). It can take seconds: a big club is slow to answer.
     */
    fun getClub(id: Long): Single<ClubDetails>

    fun getRanobe(id: Long): Single<ListStart<Manga>>

    /** The clubs that the club [id] links to. */
    fun getLinkedClubs(id: Long): Single<ListStart<Club>>

    /** What the club [id] lets the signed-in user do in its topics. As slow as [getClub]. */
    fun getAccess(id: Long): Single<ClubAccess>
}
