package com.gnoemes.shikimori.utils.widgets

import android.content.Context
import android.view.View
import androidx.annotation.IdRes
import androidx.recyclerview.widget.RecyclerView

/**
 * A page made as one list whose last row can say that there is nothing more («Нет комментариев»): the row with the id [endId]
 * stands in the middle of what the rows above leave of the screen. It is moved there as it is drawn, since a row that is only
 * as tall as it must be leaves the page with nothing to scroll.
 */
class CenteredEndLayoutManager(
        context: Context,
        @IdRes private val endId: Int,
        columns: Int = 1
) : NoAutoScrollLayoutManager(context, columns) {

    override fun onLayoutChildren(recycler: RecyclerView.Recycler, state: RecyclerView.State) {
        //also for a row that this layout puts away: it comes back as it is
        endView()?.translationY = 0f
        super.onLayoutChildren(recycler, state)
        endView()?.let { it.translationY = (height - getDecoratedBottom(it)).coerceAtLeast(0) / 2f }
    }

    private fun endView(): View? = getChildAt(childCount - 1)?.takeIf { it.id == endId }
}
