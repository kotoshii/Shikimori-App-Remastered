package com.gnoemes.shikimori.presentation.view.contest.list.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemContestProposalsBinding
import com.gnoemes.shikimori.entity.contest.presentation.ContestProposalsRow
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

class ContestProposalsAdapterDelegate(
        private val callback: () -> Unit
) : AbsListItemAdapterDelegate<ContestProposalsRow, Any, ContestProposalsAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ContestProposalsRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_contest_proposals))

    override fun onBindViewHolder(item: ContestProposalsRow, holder: ViewHolder, payloads: MutableList<Any>) = Unit

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        init {
            ItemContestProposalsBinding.bind(view).contestProposalsView.onClick { callback() }
        }
    }
}
