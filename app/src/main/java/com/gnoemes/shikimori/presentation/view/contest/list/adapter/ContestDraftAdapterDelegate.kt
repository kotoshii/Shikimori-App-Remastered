package com.gnoemes.shikimori.presentation.view.contest.list.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemContestDraftBinding
import com.gnoemes.shikimori.entity.contest.presentation.ContestDraftRow
import com.gnoemes.shikimori.utils.inflate
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

class ContestDraftAdapterDelegate : AbsListItemAdapterDelegate<ContestDraftRow, Any, ContestDraftAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ContestDraftRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_contest_draft))

    override fun onBindViewHolder(item: ContestDraftRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.nameView.text = item.name
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameView = ItemContestDraftBinding.bind(view).contestDraftView
    }
}
