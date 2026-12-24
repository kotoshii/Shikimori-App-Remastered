package com.gnoemes.shikimori.data.repository.common

import com.gnoemes.shikimori.data.repository.user.UserRepository
import com.gnoemes.shikimori.utils.network.ShikimoriSiteCookies
import javax.inject.Inject

/** The user's login on the site itself, for what the site closes to guests. Everything else is asked for as a guest. */
class SiteLogin @Inject constructor(
        private val userRepository: UserRepository,
        private val siteCookies: ShikimoriSiteCookies
) {

    //null for a guest of the app too, who can still have a login in the in-app browser
    fun cookies(): String? = if (userRepository.isSignedIn()) siteCookies.header() else null
}
