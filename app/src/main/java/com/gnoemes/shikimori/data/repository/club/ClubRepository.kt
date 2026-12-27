package com.gnoemes.shikimori.data.repository.club

import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.club.domain.ClubAccess
import com.gnoemes.shikimori.entity.common.domain.Page
import io.reactivex.Single

interface ClubRepository {

    /** All clubs, or those with [search] in the name. */
    fun getClubs(search: String?, page: Int, limit: Int): Single<Page<Club>>

    /** What the club [id] lets the signed-in user do in its topics. */
    fun getAccess(id: Long): Single<ClubAccess>
}
