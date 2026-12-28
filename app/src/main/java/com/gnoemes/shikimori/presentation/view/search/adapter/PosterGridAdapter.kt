package com.gnoemes.shikimori.presentation.view.search.adapter

import android.view.View
import android.view.ViewGroup
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemPosterCellSkeletonBinding
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.PageSkeletonItem
import com.gnoemes.shikimori.presentation.view.common.adapter.GridCellSkeletonAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.adapter.GridCells
import com.gnoemes.shikimori.presentation.view.common.adapter.GridPageSkeletonAdapterDelegate
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.visibleIf

/** The catalog's cards in [cells], with grey cards while they load. [hasLine]: a card has a line under the name. */
class PosterGridAdapter(
        imageLoader: ImageLoader,
        cells: GridCells,
        look: CatalogCardLook,
        private val hasLine: Boolean,
        callback: (Type, Long) -> Unit
) : SearchAdapter(imageLoader, callback) {

    override val pageLoadingRow: Any = PageSkeletonItem

    init {
        setLook(look)
        delegatesManager.apply {
            addDelegate(GridCellSkeletonAdapterDelegate(::createSkeleton))
            addDelegate(GridPageSkeletonAdapterDelegate(cells, ::createSkeleton))
        }
    }

    private fun createSkeleton(parent: ViewGroup): View = parent.inflate(R.layout.item_poster_cell_skeleton).apply {
        ItemPosterCellSkeletonBinding.bind(this).skeletonLineView.visibleIf { hasLine }
    }
}
