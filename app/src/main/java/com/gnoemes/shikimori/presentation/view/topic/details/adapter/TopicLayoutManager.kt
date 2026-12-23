package com.gnoemes.shikimori.presentation.view.topic.details.adapter

import android.content.Context
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.utils.widgets.NoAutoScrollLayoutManager

/**
 * The topic page's list. «Нет комментариев», its last row, stands in the middle of what the post leaves of the screen: moved
 * there as it is drawn, since a row that is only as tall as it must be leaves the page with nothing to scroll.
 */
class TopicLayoutManager(context: Context, columns: Int) : NoAutoScrollLayoutManager(context, columns) {

    override fun onLayoutChildren(recycler: RecyclerView.Recycler, state: RecyclerView.State) {
        //also for a row that this layout puts away: it comes back as it is
        noCommentsView()?.translationY = 0f
        super.onLayoutChildren(recycler, state)
        noCommentsView()?.let { it.translationY = (height - getDecoratedBottom(it)).coerceAtLeast(0) / 2f }
    }

    private fun noCommentsView(): View? = getChildAt(childCount - 1)?.takeIf { it.id == R.id.noCommentsView }
}
