package com.gnoemes.shikimori.presentation.view.clubs.list.adapter

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.club.presentation.UserClubViewModel
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.PageSkeletonItem
import com.gnoemes.shikimori.entity.common.presentation.UserRowSkeleton
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.presentation.view.clubs.adapter.UserClubAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.adapter.LayoutRowAdapterDelegate
import com.gnoemes.shikimori.utils.images.ImageLoader

/** The clubs that a club links to. Without their numbers a row is as high as a user's, and so is a grey one. */
class LinkedClubsAdapter(imageLoader: ImageLoader, navigationCallback: (Type, Long) -> Unit) : BasePaginationAdapter() {

    override val pageLoadingRow: Any = PageSkeletonItem

    init {
        delegatesManager.apply {
            addDelegate(UserClubAdapterDelegate(imageLoader, navigationCallback))
            addDelegate(LayoutRowAdapterDelegate(UserRowSkeleton, R.layout.item_user_row_skeleton))
            addDelegate(LayoutRowAdapterDelegate(PageSkeletonItem, R.layout.item_user_page_skeleton))
        }
    }

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean =
            if (oldItem is UserClubViewModel && newItem is UserClubViewModel) oldItem.id == newItem.id
            else oldItem == newItem

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}
