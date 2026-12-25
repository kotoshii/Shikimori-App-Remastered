package com.gnoemes.shikimori.presentation.view.common.widget

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.EditText
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout

/**
 * A row with user text in it that has a tap of its own ([onFreeTap]): on the plain words and the empty space, while links,
 * spoilers, pictures and the row's other controls keep theirs. A long press still selects words, and the tap that ends a
 * selection does only that. The tap is the row's alone: the text under it does not take the focus, so a comment being typed
 * keeps its box and its format buttons (P15-T1 Q65). The row shows the press as any other, with its `android:foreground`.
 */
class FreeTapLayout(context: Context, attrs: AttributeSet?) : ConstraintLayout(context, attrs) {

    var onFreeTap: (() -> Unit)? = null

    /** Whether the tap does something now: no press is shown for one that does not. */
    var hasFreeTap: () -> Boolean = { true }

    private val taps = FreeTaps(this, onHeld = { if (hasFreeTap() && !hasSelectedWords()) press(it) }, onLetGo = { isPressed = false })
    private val letGo = Runnable { isPressed = false }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        //also as it ends: the phone may take it for a long press, and select a word, before the detector does
        val isRowsTap = taps.isFreeTap(ev) && !hasSelectedWords()
        if (ev.actionMasked == MotionEvent.ACTION_DOWN && hasSelectedWords()) taps.cancel()
        if (!isRowsTap) {
            //the page took the touch for its scroll, or something in the row answered it
            if (ev.actionMasked == MotionEvent.ACTION_UP || ev.actionMasked == MotionEvent.ACTION_CANCEL) isPressed = false
            super.dispatchTouchEvent(ev)
            return true
        }
        //a text takes the focus as the finger goes up on it, so for the text this touch came to nothing
        val end = MotionEvent.obtain(ev).apply { action = MotionEvent.ACTION_CANCEL }
        super.dispatchTouchEvent(end)
        end.recycle()
        if (hasFreeTap()) {
            //a quick tap ends before it is held: shown for as long as a button shows it
            if (!isPressed) press(ev)
            postDelayed(letGo, ViewConfiguration.getPressedStateDuration().toLong())
        }
        onFreeTap?.invoke()
        return true
    }

    //the ripple starts under the finger
    private fun press(ev: MotionEvent) {
        removeCallbacks(letGo)
        drawableHotspotChanged(ev.x, ev.y)
        isPressed = true
    }

    //the press is the row's, not of what is in it
    override fun dispatchSetPressed(pressed: Boolean) = Unit

    //the row can come back for another comment
    override fun onDetachedFromWindow() {
        removeCallbacks(letGo)
        isPressed = false
        super.onDetachedFromWindow()
    }

    //in this row or another one; words selected in a box where the user types are another thing
    private fun hasSelectedWords(): Boolean = (rootView.findFocus() as? TextView)?.let { it !is EditText && it.hasSelection() } == true
}
