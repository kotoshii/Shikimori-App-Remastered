package com.gnoemes.shikimori.presentation.view.main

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
}
