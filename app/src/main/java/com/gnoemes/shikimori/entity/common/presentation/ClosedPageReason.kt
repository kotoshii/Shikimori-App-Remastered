package com.gnoemes.shikimori.entity.common.presentation

/**
 * Why the site does not show something 18+ to the user. It refuses all of them alike (`CensoredPageException`). [action]: what can
 * help.
 */
enum class ClosedPageReason(val action: BlockErrorAction) {

    GUEST(BlockErrorAction.SIGN_IN),

    /** The user's login on the site has ended, the app's has not. */
    SITE_LOGIN(BlockErrorAction.SIGN_IN),

    /** The user's settings on the site hide 18+. */
    SITE_SETTINGS(BlockErrorAction.OPEN_SITE_SETTINGS)
}
