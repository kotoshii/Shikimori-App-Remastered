package com.gnoemes.shikimori.presentation.view.forum.adapter

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.presentation.view.common.adapter.BaseAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.ListDividerAdapterDelegate

class ForumAdapter(callback: (ForumType) -> Unit) : BaseAdapter<Any>() {

    init {
        delegatesManager.apply {
            addDelegate(ForumRowAdapterDelegate(callback))
            addDelegate(ListDividerAdapterDelegate(R.layout.item_link_rows_divider))
        }
    }

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}
