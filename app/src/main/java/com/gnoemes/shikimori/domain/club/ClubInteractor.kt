package com.gnoemes.shikimori.domain.club

import com.gnoemes.shikimori.entity.club.domain.ClubAccess
import io.reactivex.Single

interface ClubInteractor {

    /** What the club [id] lets the signed-in user do in its topics. It can take seconds: a big club is slow to answer. */
    fun getAccess(id: Long): Single<ClubAccess>
}
