package com.gnoemes.shikimori.presentation.view.topic.details.adapter

/**
 * Which comments are folded, and where (S7 §3.2, P14-T1 Q77): one taller than half of what the page shows of its list, at a third
 * of it. Two numbers, so that a comment a little longer than the cut is never folded. Counted from the screen and not from the
 * list, which is low while the keyboard is open: a comment must not be folded because the user types.
 */
class CommentFold(screenHeightDp: Int) {

    private val listHeightDp = (screenHeightDp - BARS_DP).coerceAtLeast(MIN_LIST_DP)

    val overDp: Int = listHeightDp / 2
    val cutDp: Int = listHeightDp / 3

    private companion object {
        /** The toolbar and the bottom bar. */
        const val BARS_DP = 112
        /** A phone on its side, a small window: four lines at least are left of a cut comment. */
        const val MIN_LIST_DP = 240
    }
}
