package com.gnoemes.shikimori.presentation.view.topic.list.adapter

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.PageSkeletonItem
import com.gnoemes.shikimori.entity.topic.presentation.NewTopicRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicSiteFormRow
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.utils.images.ImageLoader

class TopicListAdapter(
        imageLoader: ImageLoader,
        navigationCallback: (Type, Long) -> Unit,
        siteFormCallback: () -> Unit,
        hasPictures: Boolean,
        siteFormPlace: TopicSiteFormAdapterDelegate.Place = TopicSiteFormAdapterDelegate.Place.LIST,
        nicknameCallback: (String) -> Unit = {},
        newTopicCallback: () -> Unit = {}
) : BasePaginationAdapter() {

    override val pageLoadingRow: Any = PageSkeletonItem

    init {
        delegatesManager.apply {
            addDelegate(TopicSiteFormAdapterDelegate(siteFormCallback, siteFormPlace))
            addDelegate(NewTopicAdapterDelegate(newTopicCallback))
            addDelegate(TopicCardAdapterDelegate(imageLoader, navigationCallback, nicknameCallback = nicknameCallback))
            addDelegate(TopicCardSkeletonAdapterDelegate())
            addDelegate(TopicPageSkeletonAdapterDelegate(hasPictures))
        }
    }

    /** The rows at the list's ends bring their own gaps. */
    fun hasOwnSpacing(position: Int) = items.getOrNull(position).let { it is TopicSiteFormRow || it is NewTopicRow } || isEndRowAt(position)

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean = when {
        oldItem is TopicCardViewModel && newItem is TopicCardViewModel -> oldItem.id == newItem.id
        oldItem is NewTopicRow && newItem is NewTopicRow -> true
        else -> oldItem == newItem
    }

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}
