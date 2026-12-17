package com.gnoemes.shikimori.utils.widgets

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * Even gaps between a grid's cells. [fullWidth] rows (a paged list's end row) take the list's whole width, its
 * side padding too, so their own paddings place them as in a plain list.
 */
class GridItemDecorator(
        private val spacing: Int,
        private val margin: Int = spacing,
        private val fullWidth: (position: Int) -> Boolean = { false }
) : RecyclerView.ItemDecoration() {

    private val halfSpacing = spacing / 2

    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        val columns = (parent.layoutManager as? GridLayoutManager)?.spanCount ?: 1
        //the last row's index: itemCount / columns was one past it when the items fill that row, so it
        //got half the gap at the bottom (T5-32)
        val lastRow = ((parent.adapter?.itemCount ?: 1) - 1).coerceAtLeast(0) / columns

        val pos = parent.getChildAdapterPosition(view)

        fun setTopSpacing() {
            if (pos / columns + 1 == 1) {
                outRect.top = margin
            } else {
                outRect.top = halfSpacing
            }
        }

        fun setBottomSpacing() {
            if (pos / columns == lastRow) {
                outRect.bottom = margin
            } else {
                outRect.bottom = halfSpacing
            }
        }

        fun setLeftSpacing() {
            if (pos % columns == 0) {
                outRect.left = margin
            } else {
                outRect.left = halfSpacing
            }
        }

        fun setRightSpacing() {
            if (pos % columns == columns - 1) {
                outRect.right = margin
            } else {
                outRect.right = halfSpacing
            }
        }

        setTopSpacing()
        setBottomSpacing()
        if (pos != RecyclerView.NO_POSITION && fullWidth(pos)) {
            outRect.left = -parent.paddingLeft
            outRect.right = -parent.paddingRight
        } else {
            setLeftSpacing()
            setRightSpacing()
        }
    }
}