package com.gnoemes.shikimori.presentation.view.review.adapter

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.PageSkeletonItem
import com.gnoemes.shikimori.entity.review.presentation.NewReviewRow
import com.gnoemes.shikimori.entity.review.presentation.ReviewCardViewModel
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.LayoutRowAdapterDelegate
import com.gnoemes.shikimori.utils.images.ImageLoader

/** A title's reviews, with the button for a new one over them. */
class ReviewsAdapter(
        imageLoader: ImageLoader,
        newReviewCallback: () -> Unit,
        reviewCallback: (ReviewCardViewModel) -> Unit,
        editCallback: (ReviewCardViewModel) -> Unit,
        deleteCallback: (ReviewCardViewModel) -> Unit,
        navigationCallback: (Type, Long) -> Unit
) : BasePaginationAdapter() {

    override val pageLoadingRow: Any = PageSkeletonItem

    init {
        delegatesManager.apply {
            addDelegate(NewReviewAdapterDelegate(newReviewCallback))
            addDelegate(ReviewCardAdapterDelegate(imageLoader, reviewCallback, editCallback, deleteCallback, navigationCallback))
            addDelegate(ReviewSkeletonAdapterDelegate())
            addDelegate(LayoutRowAdapterDelegate(PageSkeletonItem, R.layout.item_review_page_skeleton))
        }
    }

    /** The button has gaps of its own, as the end row. */
    fun hasOwnSpacing(position: Int): Boolean = items.getOrNull(position) is NewReviewRow || isEndRowAt(position)

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean = when {
        oldItem is ReviewCardViewModel && newItem is ReviewCardViewModel -> oldItem.review.id == newItem.review.id
        oldItem is NewReviewRow && newItem is NewReviewRow -> true
        else -> oldItem == newItem
    }

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}
