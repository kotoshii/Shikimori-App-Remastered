package com.gnoemes.shikimori.presentation.view.common.widget

import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import com.gnoemes.shikimori.presentation.view.common.widget.shikimori.ShikimoriTextView

/**
 * The taps on [view] that nothing in it answers: not a link, a spoiler or a picture in its user text, nor a view with a tap
 * of its own. [view] asks about every touch in its `dispatchTouchEvent`, before its children get it. Not a click listener:
 * text that can be selected takes the touches itself, and its first tap only gives it the focus.
 *
 * @param onHeld the finger stays where such a tap would be, long enough not to be a scroll
 * @param onLetGo it is a scroll or a long press after all
 */
class FreeTaps(
        private val view: ViewGroup,
        private val onHeld: (MotionEvent) -> Unit = {},
        private val onLetGo: () -> Unit = {}
) {

    //the touch that goes on now has nothing else to do
    private var isFree = false

    private val taps = GestureDetector(view.context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onSingleTapUp(e: MotionEvent): Boolean = isFree

        override fun onShowPress(e: MotionEvent) {
            if (isFree) onHeld(e)
        }

        override fun onScroll(e1: MotionEvent?, e2: MotionEvent, distanceX: Float, distanceY: Float): Boolean {
            onLetGo()
            return false
        }

        override fun onLongPress(e: MotionEvent) = onLetGo()
    })

    /** True as [ev] ends such a tap. */
    fun isFreeTap(ev: MotionEvent): Boolean {
        //looked up before the text gets the touch: a spoiler it opens moves what is under the finger
        if (ev.actionMasked == MotionEvent.ACTION_DOWN) isFree = !view.answersTapAt(ev.x, ev.y)
        //the listener answers nothing but the tap
        return taps.onTouchEvent(ev)
    }

    /** The touch turned out to be for something else. */
    fun cancel() {
        isFree = false
    }

    //[x] and [y] in this view's own pixels
    private fun View.answersTapAt(x: Float, y: Float): Boolean {
        if (this is ShikimoriTextView) return hasTapAt(x, y)
        if (isClickable && hasOnClickListeners()) return true
        val group = this as? ViewGroup ?: return false
        return (0 until group.childCount).map { group.getChildAt(it) }.any { child ->
            val childX = x + group.scrollX - child.left
            val childY = y + group.scrollY - child.top
            child.visibility == View.VISIBLE && childX >= 0 && childX < child.width && childY >= 0 && childY < child.height &&
                    child.answersTapAt(childX, childY)
        }
    }
}
