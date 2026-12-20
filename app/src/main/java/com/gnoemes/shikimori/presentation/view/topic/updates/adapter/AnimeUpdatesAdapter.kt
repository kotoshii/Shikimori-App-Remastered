package com.gnoemes.shikimori.presentation.view.topic.updates.adapter

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.PageSkeletonItem
import com.gnoemes.shikimori.entity.topic.presentation.AnimeUpdateSkeleton
import com.gnoemes.shikimori.entity.topic.presentation.AnimeUpdateViewModel
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.LayoutRowAdapterDelegate
import com.gnoemes.shikimori.utils.images.ImageLoader

class AnimeUpdatesAdapter(
        imageLoader: ImageLoader,
        navigationCallback: (Type, Long) -> Unit
) : BasePaginationAdapter() {

    override val pageLoadingRow: Any = PageSkeletonItem

    init {
        delegatesManager.apply {
            addDelegate(AnimeUpdateAdapterDelegate(imageLoader, navigationCallback))
            addDelegate(LayoutRowAdapterDelegate(AnimeUpdateSkeleton, R.layout.item_anime_update_skeleton))
            addDelegate(LayoutRowAdapterDelegate(PageSkeletonItem, R.layout.item_anime_update_page_skeleton))
        }
    }

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean =
            if (oldItem is AnimeUpdateViewModel && newItem is AnimeUpdateViewModel) oldItem.id == newItem.id
            else oldItem == newItem

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}
