package com.gnoemes.shikimori.presentation.view.contest.list.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemContestGroupBinding
import com.gnoemes.shikimori.entity.contest.presentation.ContestGroupRow
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.nameRes
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

class ContestGroupAdapterDelegate : AbsListItemAdapterDelegate<ContestGroupRow, Any, ContestGroupAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ContestGroupRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_contest_group))

    override fun onBindViewHolder(item: ContestGroupRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.nameView.setText(item.group.nameRes)
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameView = ItemContestGroupBinding.bind(view).contestGroupView
    }
}
