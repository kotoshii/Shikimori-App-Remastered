package com.gnoemes.shikimori.utils.widgets

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

/**
 * [space] above every row, and more before the first and after the last with [firstAndLastDoubleOrCustomSpacing].
 * [ownSpacing] rows get none: they bring their own (a paged list's end row, the failed line: 8 dp above it and 16 dp
 * below looked uneven, P13-T2 stage 4 Q9). [spaceAfterOwn]: above a row that stands right under one of them.
 */
class VerticalSpaceItemDecorator(
        private val space: Int,
        private val firstAndLastDoubleOrCustomSpacing: Boolean = false,
        private val firstCustomSpacing: Int = -1,
        private val lastCustomSpacing: Int = -1,
        private val ownSpacing: (position: Int) -> Boolean = { false },
        private val spaceAfterOwn: Int = space
) : RecyclerView.ItemDecoration() {

    private val firstHasCustom: Boolean
        get() = firstCustomSpacing != -1

    private val lastHasCustom: Boolean
        get() = lastCustomSpacing != -1

    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        val pos = parent.getChildAdapterPosition(view)
        val lastIndex = parent.adapter?.itemCount?.minus(1)
        if (pos != RecyclerView.NO_POSITION && ownSpacing(pos)) return

        outRect.top = if (pos > 0 && ownSpacing(pos - 1)) spaceAfterOwn else space
        if (pos == lastIndex) outRect.bottom = space

        if (firstAndLastDoubleOrCustomSpacing && (pos == 0 || pos == lastIndex)) {
            if (pos == 0) outRect.top = if (!firstHasCustom) space * 2 else firstCustomSpacing
            else outRect.bottom = if (!lastHasCustom) space * 2 else lastCustomSpacing
        }
    }
}