package com.gnoemes.shikimori.presentation.view.comment.input

import android.content.Context
import android.graphics.Rect
import android.util.AttributeSet
import android.view.View
import android.widget.EditText
import androidx.core.widget.NestedScrollView

/**
 * What the comment input's text scrolls in: the small box, up to `android:maxHeight`, the full-screen page, and a form's page, where
 * the fields scroll with the text.
 *
 * Android's own scroll view brings the whole focused box into view, so with a long text the page moved at every tap. Here the text's
 * box stays where it is, and only its caret is followed: while the user types, and as the keyboard takes a part of the page, if the
 * caret was in view until then. Whoever has scrolled away from it, to the fields, stays there (P15-T6, the test of stage 1).
 */
class InputScrollView(context: Context, attrs: AttributeSet?) : NestedScrollView(context, attrs) {

    private val maxHeight = maxHeightOf(context, attrs)

    //what is taking the focus right now, and has not got it yet
    private var focusing: View? = null

    private val showCaret = Runnable { focusedBox?.let { it.bringPointIntoView(it.selectionEnd.coerceAtLeast(0)) } }

    private val focusedBox: BbEditText?
        get() = findFocus() as? BbEditText

    init {
        //the screen's toolbar must not follow this scroll. Not in the layout: the scroll view turns it on as it is made
        isNestedScrollingEnabled = false
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) =
            super.onMeasure(widthMeasureSpec, cappedHeight(heightMeasureSpec, maxHeight))

    override fun requestChildFocus(child: View, focused: View) {
        focusing = focused
        super.requestChildFocus(child, focused)
        focusing = null
    }

    //for a box that takes the focus or has it, for a caret, and for a change of the page's height alike. A caret's line is always lower
    //than its box, which has a padding
    override fun computeScrollDeltaToGetChildRectOnScreen(rect: Rect): Int =
            if (staysAt(focusing ?: findFocus(), rect)) 0 else super.computeScrollDeltaToGetChildRectOnScreen(rect)

    private fun staysAt(focused: View?, rect: Rect): Boolean = when (focused) {
        null -> false
        is BbEditText -> rect.height() == focused.height && isSeen(rect, height)
        is EditText -> false
        //a text of the preview that was tapped: nothing there is typed into (as in NoAutoScrollView)
        else -> isInTouchMode
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val wasCaretSeen = focusedBox?.let { box ->
            isSeen(box.caretLine().also { offsetDescendantRectToMyCoords(box, it) }, oldh)
        }
        super.onSizeChanged(w, h, oldw, oldh)
        if (h < oldh && wasCaretSeen == true) post(showCaret)
    }

    private fun isSeen(rect: Rect, pageHeight: Int): Boolean = rect.top < scrollY + pageHeight && rect.bottom > scrollY

    override fun onDetachedFromWindow() {
        removeCallbacks(showCaret)
        super.onDetachedFromWindow()
    }
}

/** `android:maxHeight` of a scroll view, which Android's own ones do not read; 0 for none. */
internal fun maxHeightOf(context: Context, attrs: AttributeSet?): Int {
    val values = context.obtainStyledAttributes(attrs, intArrayOf(android.R.attr.maxHeight))
    return values.getDimensionPixelSize(0, 0).also { values.recycle() }
}

/** What to measure a view with so that it is as high as its content, up to [maxHeight]. */
internal fun cappedHeight(heightMeasureSpec: Int, maxHeight: Int): Int {
    val mode = View.MeasureSpec.getMode(heightMeasureSpec)
    if (maxHeight == 0 || mode == View.MeasureSpec.EXACTLY) return heightMeasureSpec
    val room = if (mode == View.MeasureSpec.UNSPECIFIED) maxHeight else minOf(maxHeight, View.MeasureSpec.getSize(heightMeasureSpec))
    return View.MeasureSpec.makeMeasureSpec(room, View.MeasureSpec.AT_MOST)
}
