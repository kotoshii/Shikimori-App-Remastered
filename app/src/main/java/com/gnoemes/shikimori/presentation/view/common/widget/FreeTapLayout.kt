package com.gnoemes.shikimori.presentation.view.common.widget

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.widget.EditText
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout

/**
 * A row with user text in it that has a tap of its own ([onFreeTap]): on the plain words and the empty space, while links,
 * spoilers, pictures and the row's other controls keep theirs. A long press still selects words, and the tap that ends a
 * selection does only that. The tap is the row's alone: the text under it does not take the focus, so a comment being typed
 * keeps its box and its format buttons (P15-T1 Q65).
 */
class FreeTapLayout(context: Context, attrs: AttributeSet?) : ConstraintLayout(context, attrs) {

    var onFreeTap: (() -> Unit)? = null

    private val taps = FreeTaps(this)

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        //also as it ends: the phone may take it for a long press, and select a word, before the detector does
        val isRowsTap = taps.isFreeTap(ev) && !hasSelectedWords()
        if (ev.actionMasked == MotionEvent.ACTION_DOWN && hasSelectedWords()) taps.cancel()
        if (!isRowsTap) {
            super.dispatchTouchEvent(ev)
            return true
        }
        //a text takes the focus as the finger goes up on it, so for the text this touch came to nothing
        val end = MotionEvent.obtain(ev).apply { action = MotionEvent.ACTION_CANCEL }
        super.dispatchTouchEvent(end)
        end.recycle()
        onFreeTap?.invoke()
        return true
    }

    //in this row or another one; words selected in a box where the user types are another thing
    private fun hasSelectedWords(): Boolean = (rootView.findFocus() as? TextView)?.let { it !is EditText && it.hasSelection() } == true
}
