package com.gnoemes.shikimori.presentation.view.main

import android.view.ViewGroup

/**
 * The activity a screen with the comment input is shown in (S9 §6.6). From [followKeyboard] to
 * [stopFollowingKeyboard] the window shrinks above the keyboard rather than sliding up, so the toolbar stays and the
 * input sits on the keyboard, and the bottom bar steps aside while the keyboard is open. Other screens keep the
 * app's sliding (`adjustPan`).
 */
interface KeyboardHost {

    /** [onClosed] runs each time the keyboard goes down by itself: back, or the keyboard's own key. */
    fun followKeyboard(onClosed: () -> Unit)

    fun stopFollowingKeyboard()

    /** Known only between the two above. */
    val isKeyboardOpen: Boolean

    /** Off while a form is on screen: it takes the bottom bar's place too, and is left only by its own way back. */
    var hasBottomBar: Boolean

    /**
     * The layout that holds everything on screen, the bottom bar too, and keeps what is in it off the system bars and above
     * the keyboard: a screen may lay a view over all of it (the full-screen comment input, `FullInputOverlay`).
     */
    val overlayParent: ViewGroup
}
