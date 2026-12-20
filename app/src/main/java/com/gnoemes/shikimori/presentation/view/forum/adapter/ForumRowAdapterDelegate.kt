package com.gnoemes.shikimori.presentation.view.forum.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemLinkRowBinding
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.forum.presentation.ForumRow
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.nameRes
import com.gnoemes.shikimori.utils.onClick
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

class ForumRowAdapterDelegate(
        private val callback: (ForumType) -> Unit
) : AbsListItemAdapterDelegate<ForumRow, Any, ForumRowAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ForumRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_link_row))

    override fun onBindViewHolder(item: ForumRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemLinkRowBinding.bind(view)

        private lateinit var item: ForumRow

        init {
            itemView.onClick { callback(item.type) }
        }

        fun bind(item: ForumRow) {
            this.item = item
            binding.linkIconView.setImageResource(item.icon)
            binding.linkLabelView.setText(item.type.nameRes)
        }
    }
}
