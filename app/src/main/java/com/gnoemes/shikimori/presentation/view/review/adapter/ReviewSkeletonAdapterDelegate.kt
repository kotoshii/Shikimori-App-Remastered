package com.gnoemes.shikimori.presentation.view.review.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemReviewSkeletonBinding
import com.gnoemes.shikimori.entity.review.presentation.ReviewSkeleton
import com.gnoemes.shikimori.utils.inflate
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** A review's grey card; it shimmers only while its tab loads. */
class ReviewSkeletonAdapterDelegate : AbsListItemAdapterDelegate<ReviewSkeleton, Any, ReviewSkeletonAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ReviewSkeleton

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_review_skeleton))

    override fun onBindViewHolder(item: ReviewSkeleton, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.isLoading = item.isLoading
        holder.updateShimmer()
    }

    //the shimmer starts by itself when its view comes to the window
    override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
        super.onViewAttachedToWindow(holder)
        (holder as ViewHolder).updateShimmer()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemReviewSkeletonBinding.bind(view)

        var isLoading = false

        fun updateShimmer() = if (isLoading) binding.shimmerView.startShimmer() else binding.shimmerView.stopShimmer()
    }
}
