package com.gnoemes.shikimori.domain.club

import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.club.domain.ClubAccess
import com.gnoemes.shikimori.entity.common.domain.Page
import io.reactivex.Single

interface ClubInteractor {

    /** All clubs, or those with [search] in the name. */
    fun getClubs(search: String?, page: Int): Single<Page<Club>>

    /** What the club [id] lets the signed-in user do in its topics. It can take seconds: a big club is slow to answer. */
    fun getAccess(id: Long): Single<ClubAccess>
}
