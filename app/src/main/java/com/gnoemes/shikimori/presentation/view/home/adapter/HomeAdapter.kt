package com.gnoemes.shikimori.presentation.view.home.adapter

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.common.domain.FilterItem
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.BlockHeaderRow
import com.gnoemes.shikimori.entity.home.domain.HomeBlock
import com.gnoemes.shikimori.entity.home.domain.HomeTile
import com.gnoemes.shikimori.entity.home.presentation.ActivityEmptyRow
import com.gnoemes.shikimori.entity.home.presentation.ActivityRow
import com.gnoemes.shikimori.entity.home.presentation.ActivitySkeletonRow
import com.gnoemes.shikimori.entity.home.presentation.CatalogShortcutsRow
import com.gnoemes.shikimori.entity.home.presentation.HomeTilesRow
import com.gnoemes.shikimori.entity.home.presentation.OngoingsRow
import com.gnoemes.shikimori.entity.home.presentation.OngoingsSkeletonRow
import com.gnoemes.shikimori.entity.topic.presentation.AnimeUpdateSkeleton
import com.gnoemes.shikimori.entity.topic.presentation.AnimeUpdateViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicCompactCardSkeleton
import com.gnoemes.shikimori.presentation.view.common.adapter.BaseAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.BlockErrorAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.adapter.BlockHeaderAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.adapter.LayoutRowAdapterDelegate
import com.gnoemes.shikimori.presentation.view.topic.list.adapter.TopicCardAdapterDelegate
import com.gnoemes.shikimori.presentation.view.topic.list.adapter.TopicCompactCardSkeletonAdapterDelegate
import com.gnoemes.shikimori.presentation.view.topic.list.adapter.TopicSiteFormAdapterDelegate
import com.gnoemes.shikimori.presentation.view.topic.updates.adapter.AnimeUpdateAdapterDelegate
import com.gnoemes.shikimori.utils.images.ImageLoader

class HomeAdapter(
        imageLoader: ImageLoader,
        navigationCallback: (Type, Long) -> Unit,
        shortcutCallback: (Type, FilterItem) -> Unit,
        tileCallback: (HomeTile) -> Unit,
        blockCallback: (HomeBlock) -> Unit,
        retryCallback: (HomeBlock) -> Unit,
        siteFormCallback: () -> Unit
) : BaseAdapter<Any>() {

    init {
        delegatesManager.apply {
            addDelegate(BlockHeaderAdapterDelegate(blockCallback))
            addDelegate(BlockErrorAdapterDelegate(retryCallback))
            addDelegate(OngoingsAdapterDelegate(imageLoader, navigationCallback))
            addDelegate(LayoutRowAdapterDelegate(OngoingsSkeletonRow, R.layout.item_home_ongoings_skeleton))
            addDelegate(ActivityAdapterDelegate(imageLoader, navigationCallback))
            addDelegate(LayoutRowAdapterDelegate(ActivityEmptyRow, R.layout.item_home_activity_empty))
            addDelegate(LayoutRowAdapterDelegate(ActivitySkeletonRow, R.layout.item_home_activity_skeleton))
            addDelegate(CatalogShortcutsAdapterDelegate(shortcutCallback))
            addDelegate(HomeTilesAdapterDelegate(tileCallback))
            addDelegate(TopicSiteFormAdapterDelegate(siteFormCallback, TopicSiteFormAdapterDelegate.Place.BLOCK))
            addDelegate(TopicCardAdapterDelegate(imageLoader, navigationCallback, isCompact = true))
            addDelegate(TopicCompactCardSkeletonAdapterDelegate())
            addDelegate(AnimeUpdateAdapterDelegate(imageLoader, navigationCallback))
            addDelegate(LayoutRowAdapterDelegate(AnimeUpdateSkeleton, R.layout.item_anime_update_skeleton))
        }
    }

    fun isBlockHeader(position: Int) = items.getOrNull(position) is BlockHeaderRow<*>

    fun isCardUnderCard(position: Int) = isCard(position) && isCard(position - 1)

    private fun isCard(position: Int) = items.getOrNull(position).let { it is TopicCardViewModel || it is TopicCompactCardSkeleton }

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean =
            when (oldItem) {
                is OngoingsRow -> newItem is OngoingsRow
                is ActivityRow -> newItem is ActivityRow
                is CatalogShortcutsRow -> newItem is CatalogShortcutsRow
                is HomeTilesRow -> newItem is HomeTilesRow
                is TopicCardViewModel -> newItem is TopicCardViewModel && oldItem.id == newItem.id
                is AnimeUpdateViewModel -> newItem is AnimeUpdateViewModel && oldItem.id == newItem.id
                else -> oldItem == newItem
            }

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}
