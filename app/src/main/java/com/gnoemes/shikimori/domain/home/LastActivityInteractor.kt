package com.gnoemes.shikimori.domain.home

import com.gnoemes.shikimori.entity.home.domain.LastActivity
import io.reactivex.Maybe

interface LastActivityInteractor {

    /** What the signed-in user did last; nothing when their history has no title. */
    fun getLast(): Maybe<LastActivity>
}
