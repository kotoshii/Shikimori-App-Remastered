package com.gnoemes.shikimori.data.repository.club

import com.gnoemes.shikimori.entity.club.domain.ClubAccess
import io.reactivex.Single

interface ClubRepository {

    /** What the club [id] lets the signed-in user do in its topics. */
    fun getAccess(id: Long): Single<ClubAccess>
}
