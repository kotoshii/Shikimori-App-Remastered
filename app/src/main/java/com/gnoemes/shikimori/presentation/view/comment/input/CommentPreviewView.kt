package com.gnoemes.shikimori.presentation.view.comment.input

import android.content.Context
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import com.gnoemes.shikimori.presentation.view.common.widget.shikimori.ShikimoriTextView
import com.gnoemes.shikimori.utils.widgets.NoAutoScrollView

/**
 * «Предпросмотр» of the comment input (S9 §6.3): the rendered text, which scrolls once it is taller than
 * `android:maxHeight`. A tap on it is [onTap], back to the typed text, unless the text answers that tap itself (a link, a
 * spoiler, a picture) or the touch only stopped the scroll.
 */
class CommentPreviewView(context: Context, attrs: AttributeSet?) : NoAutoScrollView(context, attrs) {

    var onTap: (() -> Unit)? = null

    //0 for none
    private val maxHeight: Int

    //the touch that goes on now has nothing else to do
    private var isFree = false

    private val taps = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onSingleTapUp(e: MotionEvent): Boolean {
            if (isFree) onTap?.invoke()
            return false
        }
    })

    init {
        val values = context.obtainStyledAttributes(attrs, intArrayOf(android.R.attr.maxHeight))
        maxHeight = values.getDimensionPixelSize(0, 0)
        values.recycle()
        //the screen's toolbar must not follow this scroll. Not in the layout: the scroll view turns it on as it is made
        isNestedScrollingEnabled = false
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (maxHeight == 0 || MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.EXACTLY) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
            return
        }
        val room = if (MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.UNSPECIFIED) maxHeight
        else minOf(maxHeight, MeasureSpec.getSize(heightMeasureSpec))
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(room, MeasureSpec.AT_MOST))
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        //looked up before the text gets the touch: a spoiler it opens moves what is under the finger
        if (ev.actionMasked == MotionEvent.ACTION_DOWN) isFree = !answersTapAt(ev.x, ev.y)
        super.dispatchTouchEvent(ev)
        taps.onTouchEvent(ev)
        return true
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        val isScroll = super.onInterceptTouchEvent(ev)
        if (isScroll) isFree = false
        return isScroll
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
