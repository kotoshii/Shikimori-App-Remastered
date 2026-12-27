package com.gnoemes.shikimori.presentation.view.clubs.adapter

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.club.presentation.UserClubViewModel
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.PageSkeletonItem
import com.gnoemes.shikimori.entity.common.presentation.UserRowSkeleton
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.BlockErrorAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.adapter.LayoutRowAdapterDelegate
import com.gnoemes.shikimori.presentation.view.topic.list.adapter.TopicSiteFormAdapterDelegate
import com.gnoemes.shikimori.utils.images.ImageLoader

/** The paged list of all clubs, with «Создать клуб» above it. A user's own clubs: [UserClubAdapter]. */
class ClubsAdapter(
        imageLoader: ImageLoader,
        navigationCallback: (Type, Long) -> Unit,
        siteFormCallback: () -> Unit,
        numbersRetryCallback: () -> Unit
) : BasePaginationAdapter() {

    override val pageLoadingRow: Any = PageSkeletonItem

    init {
        delegatesManager.apply {
            addDelegate(TopicSiteFormAdapterDelegate(siteFormCallback, TopicSiteFormAdapterDelegate.Place.SEARCH))
            addDelegate(UserClubAdapterDelegate(imageLoader, navigationCallback))
            addDelegate(BlockErrorAdapterDelegate<Unit> { numbersRetryCallback() })
            addDelegate(LayoutRowAdapterDelegate(UserRowSkeleton, R.layout.item_club_row_skeleton))
            addDelegate(LayoutRowAdapterDelegate(PageSkeletonItem, R.layout.item_club_page_skeleton))
        }
    }

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean =
            if (oldItem is UserClubViewModel && newItem is UserClubViewModel) oldItem.id == newItem.id
            else oldItem == newItem

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}
