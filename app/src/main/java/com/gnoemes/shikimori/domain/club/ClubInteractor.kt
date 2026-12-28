package com.gnoemes.shikimori.domain.club

import com.gnoemes.shikimori.entity.anime.domain.Anime
import com.gnoemes.shikimori.entity.anime.domain.Screenshot
import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.club.domain.ClubAccess
import com.gnoemes.shikimori.entity.club.domain.ClubDetails
import com.gnoemes.shikimori.entity.club.domain.ClubNumbersPage
import com.gnoemes.shikimori.entity.common.domain.ListStart
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.manga.domain.Manga
import com.gnoemes.shikimori.entity.roles.domain.Character
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import io.reactivex.Single

interface ClubInteractor {

    /** All clubs, or those with [search] in the name. */
    fun getClubs(search: String?, page: Int): Single<Page<Club>>

    /** A page of the site's own list of the same clubs in the same order, for what the api does not say of them. */
    fun getNumbers(search: String?, page: Int): Single<ClubNumbersPage>

    /**
     * The club's own page, without what the api has apart: [getFirstRanobe], [getFirstLinkedClubs], its topics and its collections
     * (`TopicInteractor`). It can take seconds: a big club is slow to answer.
     */
    fun getClub(id: Long): Single<ClubDetails>

    fun getFirstRanobe(id: Long): Single<ListStart<Manga>>

    /** The clubs that the club [id] links to. */
    fun getFirstLinkedClubs(id: Long): Single<ListStart<Club>>

    //the same parts of a club in full

    fun getAnimes(id: Long, page: Int): Single<Page<Anime>>

    /** Without the ranobe. */
    fun getMangas(id: Long, page: Int): Single<Page<Manga>>

    fun getRanobe(id: Long, page: Int): Single<Page<Manga>>

    fun getCharacters(id: Long, page: Int): Single<Page<Character>>

    /** The newest first. */
    fun getMembers(id: Long, page: Int): Single<Page<UserBrief>>

    fun getLinkedClubs(id: Long, page: Int): Single<Page<Club>>

    fun getPictures(id: Long, page: Int): Single<Page<Screenshot>>

    /** What the club [id] lets the signed-in user do in its topics. As slow as [getClub]. */
    fun getAccess(id: Long): Single<ClubAccess>
}
