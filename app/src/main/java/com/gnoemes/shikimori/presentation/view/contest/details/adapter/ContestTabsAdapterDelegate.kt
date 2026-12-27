package com.gnoemes.shikimori.presentation.view.contest.details.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.contest.presentation.ContestTab
import com.gnoemes.shikimori.entity.contest.presentation.ContestTabsRow
import com.gnoemes.shikimori.utils.inflate
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** «Итоги» and the rounds, on the page. */
class ContestTabsAdapterDelegate(
        private val callback: (ContestTab) -> Unit
) : AbsListItemAdapterDelegate<ContestTabsRow, Any, ContestTabsAdapterDelegate.ViewHolder>() {

    /** The copy of the line under the toolbar; null while the page has no view. */
    var pinnedView: ContestTabsView? = null

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ContestTabsRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_contest_tabs))

    override fun onBindViewHolder(item: ContestTabsRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.tabsView.bind(item.tabs)
        pinnedView?.let(holder.tabsView::joinWith)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val tabsView = view as ContestTabsView

        init {
            tabsView.callback = callback
        }
    }
}
