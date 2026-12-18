package com.gnoemes.shikimori.presentation.view.topic.list.adapter

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.PageSkeletonItem
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardViewModel
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.utils.images.ImageLoader

class TopicListAdapter(
        imageLoader: ImageLoader,
        navigationCallback: (Type, Long) -> Unit,
        hasPictures: Boolean
) : BasePaginationAdapter() {

    override val pageLoadingRow: Any = PageSkeletonItem

    init {
        delegatesManager.apply {
            addDelegate(TopicCardAdapterDelegate(imageLoader, navigationCallback))
            addDelegate(TopicCardSkeletonAdapterDelegate())
            addDelegate(TopicPageSkeletonAdapterDelegate(hasPictures))
        }
    }

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean =
            oldItem is TopicCardViewModel && newItem is TopicCardViewModel && oldItem.id == newItem.id

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}
