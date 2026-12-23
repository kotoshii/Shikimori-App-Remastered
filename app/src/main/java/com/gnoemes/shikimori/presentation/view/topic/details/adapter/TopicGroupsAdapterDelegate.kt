package com.gnoemes.shikimori.presentation.view.topic.details.adapter

import android.view.View
import android.view.ViewGroup
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.topic.presentation.TopicGroupsRow
import com.gnoemes.shikimori.presentation.view.common.adapter.BaseAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.SidewaysRowAdapterDelegate
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.inflate
import com.google.android.material.chip.Chip
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** The tabs of a collection's groups; a collection can have 44. */
class TopicGroupsAdapterDelegate(
        private val callback: (Int) -> Unit
) : SidewaysRowAdapterDelegate<TopicGroupsRow>(TopicGroupsRow::class.java, R.layout.item_topic_groups, sidesDp = 16) {

    override fun createAdapter(): BaseAdapter<Any> = GroupTabsAdapter(callback)

    override fun cardsOf(row: TopicGroupsRow): List<Any> =
            row.groups.mapIndexed { index, group -> GroupTab(index, group.name, index == row.chosen) }

    override fun idsOf(row: TopicGroupsRow): List<Long> = row.groups.indices.map { it.toLong() }

    override fun onBindViewHolder(item: TopicGroupsRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.itemView.updatePadding(top = holder.itemView.dp(item.gapDp))
        super.onBindViewHolder(item, holder, payloads)
    }
}

private data class GroupTab(val index: Int, val name: String, val isChosen: Boolean)

private class GroupTabsAdapter(callback: (Int) -> Unit) : BaseAdapter<Any>() {

    init {
        delegatesManager.addDelegate(GroupTabAdapterDelegate(callback))
    }

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean =
            oldItem is GroupTab && newItem is GroupTab && oldItem.index == newItem.index

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}

private class GroupTabAdapterDelegate(
        private val callback: (Int) -> Unit
) : AbsListItemAdapterDelegate<GroupTab, Any, GroupTabAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is GroupTab

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_topic_group))

    override fun onBindViewHolder(item: GroupTab, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val chip = view as Chip
        private var item: GroupTab? = null

        init {
            chip.setOnClickListener { item?.let { callback(it.index) } }
        }

        fun bind(item: GroupTab) {
            this.item = item
            chip.text = item.name
            chip.isSelected = item.isChosen
        }
    }
}
