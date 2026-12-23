package com.gnoemes.shikimori.presentation.view.comment.input

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.transition.Fade
import androidx.transition.TransitionManager
import com.gnoemes.shikimori.databinding.LayoutCommentInputFullBinding

/**
 * The comment input's full-screen look (S9 §3.9), laid over everything in the activity's layout ([parent],
 * `KeyboardHost.overlayParent`), the bottom bar too. `CommentInputFragment` fills its [views] as it fills the small ones.
 *
 * In the activity's own window, not in a dialog's: the keyboard goes from one box to the other without closing, and a page
 * the user comes back to has this look in its first frame. In a window of its own the keyboard closed and opened again, and
 * the page showed first (P15-T1 Q62).
 */
class FullInputOverlay(private val parent: ViewGroup) {

    val views = CommentInputViews(LayoutCommentInputFullBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    private var covered: List<Covered> = emptyList()

    init {
        //the presenter fills it again
        views.root.isSaveFromParentEnabled = false
    }

    /** [animated] when the user opens it, not when it comes with a page. */
    fun open(animated: Boolean) {
        covered = (0 until parent.childCount).map { Covered(parent.getChildAt(it)) }
        if (animated) fade()
        parent.addView(views.root)
    }

    /** [onUncovered]: what was under it can take the focus again, and this look is still there, so the keyboard stays. */
    fun close(animated: Boolean, onUncovered: () -> Unit) {
        covered.forEach { it.uncover() }
        covered = emptyList()
        onUncovered()
        if (animated) fade()
        parent.removeView(views.root)
    }

    private fun fade() {
        TransitionManager.beginDelayedTransition(parent, Fade().addTarget(views.root).setDuration(FADE_MILLIS))
    }

    /** A [view] under this look: it takes no focus and is not read aloud meanwhile. The look itself catches the touches. */
    private class Covered(private val view: View) {
        private val accessibility = view.importantForAccessibility
        private val focusability = (view as? ViewGroup)?.descendantFocusability

        init {
            view.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            (view as? ViewGroup)?.descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
        }

        fun uncover() {
            view.importantForAccessibility = accessibility
            focusability?.let { (view as ViewGroup).descendantFocusability = it }
        }
    }

    private companion object {
        const val FADE_MILLIS = 200L
    }
}
