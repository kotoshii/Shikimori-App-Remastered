package com.gnoemes.shikimori.presentation.view.home.adapter

import com.gnoemes.shikimori.entity.common.presentation.BlockHeaderRow
import com.gnoemes.shikimori.entity.home.domain.HomeTile
import com.gnoemes.shikimori.entity.home.presentation.HomeTilesRow
import com.gnoemes.shikimori.presentation.view.common.adapter.BaseAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.BlockHeaderAdapterDelegate

class HomeAdapter(
        tileCallback: (HomeTile) -> Unit
) : BaseAdapter<Any>() {

    init {
        delegatesManager.apply {
            addDelegate(BlockHeaderAdapterDelegate())
            addDelegate(HomeTilesAdapterDelegate(tileCallback))
        }
    }

    fun isBlockHeader(position: Int) = items.getOrNull(position) is BlockHeaderRow

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean =
            if (oldItem is HomeTilesRow && newItem is HomeTilesRow) true
            else oldItem == newItem

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}
