package com.gnoemes.shikimori.presentation.view.contest.list.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemContestBinding
import com.gnoemes.shikimori.entity.contest.domain.Contest
import com.gnoemes.shikimori.entity.contest.presentation.ContestRow
import com.gnoemes.shikimori.utils.datesLabel
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.nameRes
import com.gnoemes.shikimori.utils.onClick
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

class ContestAdapterDelegate(
        private val callback: (Contest) -> Unit
) : AbsListItemAdapterDelegate<ContestRow, Any, ContestAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ContestRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_contest))

    override fun onBindViewHolder(item: ContestRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemContestBinding.bind(view)

        private lateinit var item: ContestRow

        init {
            itemView.onClick { callback(item.contest) }
        }

        fun bind(item: ContestRow) {
            this.item = item
            val context = itemView.context
            binding.contestNameView.text = item.contest.name
            binding.contestLineView.text = listOfNotNull(
                    item.contest.datesLabel(context, item.group),
                    item.contest.memberType?.let { context.getString(it.nameRes) }
            ).joinToString(" · ")
        }
    }
}
