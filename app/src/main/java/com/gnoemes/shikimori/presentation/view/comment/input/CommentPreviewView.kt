package com.gnoemes.shikimori.presentation.view.comment.input

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import com.gnoemes.shikimori.presentation.view.common.widget.FreeTaps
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

    private val taps = FreeTaps(this)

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
        val isTap = taps.isFreeTap(ev)
        super.dispatchTouchEvent(ev)
        if (isTap) onTap?.invoke()
        return true
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        val isScroll = super.onInterceptTouchEvent(ev)
        if (isScroll) taps.cancel()
        return isScroll
    }
}
