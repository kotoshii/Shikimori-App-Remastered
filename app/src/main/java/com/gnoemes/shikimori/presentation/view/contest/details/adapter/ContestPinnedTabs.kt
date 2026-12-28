package com.gnoemes.shikimori.presentation.view.contest.details.adapter

import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.presentation.view.common.widget.ScrollShadowAppBar
import com.gnoemes.shikimori.utils.dp

/**
 * Keeps the chips of a contest's rounds under the toolbar once the page is scrolled past them: [pinnedView], a copy of their row
 * in the [list], shows from then on, exactly over that row at first. The toolbar's shadow is under the lower one of the two bars.
 */
class ContestPinnedTabs(
        private val list: RecyclerView,
        private val adapter: ContestAdapter,
        private val pinnedView: ContestTabsView,
        private val toolbarView: ScrollShadowAppBar?
) {
    private val manager = list.layoutManager as LinearLayoutManager

    //the bar has 8 dp over its chips, and the row on the page 4
    private val rowTop = list.dp(4)

    val isShown: Boolean
        get() = pinnedView.visibility == View.VISIBLE

    init {
        list.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) = update()
        })
        //a row above the chips can grow or go without a scroll
        list.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> update() }
    }

    private fun update() {
        val position = adapter.tabsPosition
        val row = manager.findViewByPosition(position)
        val isPinned = when {
            position == RecyclerView.NO_POSITION -> false
            row != null -> row.top <= rowTop
            else -> manager.findFirstVisibleItemPosition() > position
        }
        //laid out also while it does not show, so it can be scrolled along with the row
        pinnedView.visibility = if (isPinned) View.VISIBLE else View.INVISIBLE
        toolbarView?.castsShadow = !isPinned
    }

    /** Scrolls to the first row under the chips. */
    fun showStart() = manager.scrollToPositionWithOffset(adapter.tabsPosition, rowTop)
}
