package com.gnoemes.shikimori.presentation.view.review.adapter

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.PageSkeletonItem
import com.gnoemes.shikimori.entity.review.presentation.ReviewCardViewModel
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.LayoutRowAdapterDelegate
import com.gnoemes.shikimori.utils.images.ImageLoader

/** A title's reviews. */
class ReviewsAdapter(
        imageLoader: ImageLoader,
        reviewCallback: (ReviewCardViewModel) -> Unit,
        deleteCallback: (ReviewCardViewModel) -> Unit,
        navigationCallback: (Type, Long) -> Unit
) : BasePaginationAdapter() {

    override val pageLoadingRow: Any = PageSkeletonItem

    init {
        delegatesManager.apply {
            addDelegate(ReviewCardAdapterDelegate(imageLoader, reviewCallback, deleteCallback, navigationCallback))
            addDelegate(ReviewSkeletonAdapterDelegate())
            addDelegate(LayoutRowAdapterDelegate(PageSkeletonItem, R.layout.item_review_page_skeleton))
        }
    }

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean =
            if (oldItem is ReviewCardViewModel && newItem is ReviewCardViewModel) oldItem.review.id == newItem.review.id
            else oldItem == newItem

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}
