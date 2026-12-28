package com.gnoemes.shikimori.presentation.view.common.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemBlockHeaderBinding
import com.gnoemes.shikimori.entity.common.presentation.BlockHeaderRow
import com.gnoemes.shikimori.entity.common.presentation.BlockSiteButton
import com.gnoemes.shikimori.utils.grouped
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onSiteClick
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

class BlockHeaderAdapterDelegate<Block : Any>(
        private val callback: (Block) -> Unit,
        private val siteCallback: (Block) -> Unit = {}
) : AbsListItemAdapterDelegate<BlockHeaderRow<Block>, Any, BlockHeaderAdapterDelegate<Block>.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is BlockHeaderRow<*>

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_block_header))

    override fun onBindViewHolder(item: BlockHeaderRow<Block>, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemBlockHeaderBinding.bind(view)

        fun bind(item: BlockHeaderRow<Block>) {
            binding.blockTitleView.text = if (item.name == null) itemView.context.getString(item.title)
            else itemView.context.getString(item.title, item.name)
            binding.blockCountView.text = item.count?.grouped()
            binding.blockCountView.visibleIf { item.count != null }
            binding.blockOpensView.visibleIf { item.opens != null }
            itemView.setOnClickListener { item.opens?.let(callback) }
            //a title that opens nothing takes no tap: no ripple
            itemView.isClickable = item.opens != null
            bindSiteButton(item.site)
        }

        private fun bindSiteButton(site: BlockSiteButton<Block>?) = with(binding.blockSiteView) {
            visibleIf { site != null }
            if (site == null) return@with
            setText(site.text)
            onSiteClick { siteCallback(site.block) }
        }
    }
}
