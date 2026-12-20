package com.gnoemes.shikimori.presentation.view.home.adapter

import com.gnoemes.shikimori.entity.common.domain.FilterItem
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.BlockHeaderRow
import com.gnoemes.shikimori.entity.home.domain.HomeTile
import com.gnoemes.shikimori.entity.home.presentation.CatalogShortcutsRow
import com.gnoemes.shikimori.entity.home.presentation.HomeTilesRow
import com.gnoemes.shikimori.presentation.view.common.adapter.BaseAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.BlockHeaderAdapterDelegate

class HomeAdapter(
        shortcutCallback: (Type, FilterItem) -> Unit,
        tileCallback: (HomeTile) -> Unit
) : BaseAdapter<Any>() {

    init {
        delegatesManager.apply {
            addDelegate(BlockHeaderAdapterDelegate())
            addDelegate(CatalogShortcutsAdapterDelegate(shortcutCallback))
            addDelegate(HomeTilesAdapterDelegate(tileCallback))
        }
    }

    fun isBlockHeader(position: Int) = items.getOrNull(position) is BlockHeaderRow

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean =
            when (oldItem) {
                is CatalogShortcutsRow -> newItem is CatalogShortcutsRow
                is HomeTilesRow -> newItem is HomeTilesRow
                else -> oldItem == newItem
            }

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}
