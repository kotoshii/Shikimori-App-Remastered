package com.gnoemes.shikimori.presentation.presenter.common

import android.util.Log
import com.gnoemes.shikimori.domain.user.UserInteractor
import com.gnoemes.shikimori.presentation.presenter.base.LoadSlot

/**
 * Whether the site still knows the user who is signed in to the app, for a list that has less for a guest of the site. The site
 * answers a user whose login there has ended as it does a guest, and the list has nothing to tell it by: so the site is asked
 * whom it knows. A question that failed changes nothing.
 *
 * [showStrip]: the strip that says so (`SiteLoginView`), until the user closes it. [onRead]: the site has answered; whether the
 * login was old before.
 */
class SiteLoginCheck(
        private val load: LoadSlot,
        private val userInteractor: UserInteractor,
        private val showStrip: (Boolean) -> Unit,
        private val onRead: (wasOld: Boolean) -> Unit
) {

    /** The site does not know the user, who is signed in to the app. */
    var isOld = false
        private set

    private var isStripClosed = false

    fun check() {
        if (!userInteractor.isSignedIn()) {
            load.cancel()
            isOld = false
            show()
            return
        }
        load.start {
            userInteractor.isSignedInOnSite()
                    .subscribe(this::onAnswer) { Log.w(TAG, "the login on the site is not known", it) }
        }
    }

    fun closeStrip() {
        isStripClosed = true
        show()
    }

    private fun onAnswer(isKnown: Boolean) {
        val wasOld = isOld
        isOld = !isKnown
        show()
        onRead(wasOld)
    }

    private fun show() = showStrip(isOld && !isStripClosed)

    private companion object {
        const val TAG = "SiteLogin"
    }
}
