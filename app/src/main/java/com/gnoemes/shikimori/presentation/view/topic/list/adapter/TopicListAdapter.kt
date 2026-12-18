package com.gnoemes.shikimori.presentation.view.topic.list.adapter

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardViewModel
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.utils.images.ImageLoader

class TopicListAdapter(
        imageLoader: ImageLoader,
        navigationCallback: (Type, Long) -> Unit
) : BasePaginationAdapter() {

    init {
        delegatesManager.addDelegate(TopicCardAdapterDelegate(imageLoader, navigationCallback))
    }

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean =
            oldItem is TopicCardViewModel && newItem is TopicCardViewModel && oldItem.id == newItem.id

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}
