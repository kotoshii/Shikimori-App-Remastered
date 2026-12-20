package com.gnoemes.shikimori.presentation.view.common.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemBlockHeaderBinding
import com.gnoemes.shikimori.entity.common.presentation.BlockHeaderRow
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

class BlockHeaderAdapterDelegate<Block : Any>(
        private val callback: (Block) -> Unit
) : AbsListItemAdapterDelegate<BlockHeaderRow<Block>, Any, BlockHeaderAdapterDelegate<Block>.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is BlockHeaderRow<*>

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_block_header))

    override fun onBindViewHolder(item: BlockHeaderRow<Block>, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemBlockHeaderBinding.bind(view)

        fun bind(item: BlockHeaderRow<Block>) {
            binding.blockTitleView.setText(item.title)
            binding.blockOpensView.visibleIf { item.opens != null }
            itemView.setOnClickListener { item.opens?.let(callback) }
            //a title that opens nothing takes no tap: no ripple
            itemView.isClickable = item.opens != null
        }
    }
}
