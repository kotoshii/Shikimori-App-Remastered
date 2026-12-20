package com.gnoemes.shikimori.presentation.view.topic.list.adapter

import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.updateLayoutParams
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemTopicCardCompactSkeletonBinding
import com.gnoemes.shikimori.databinding.ItemTopicCardSkeletonBinding
import com.gnoemes.shikimori.databinding.ItemTopicPageSkeletonBinding
import com.gnoemes.shikimori.entity.common.presentation.PageSkeletonItem
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardSkeleton
import com.gnoemes.shikimori.entity.topic.presentation.TopicCompactCardSkeleton
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** A card of the first page while it loads. */
class TopicCardSkeletonAdapterDelegate : AbsListItemAdapterDelegate<TopicCardSkeleton, Any, TopicCardSkeletonAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TopicCardSkeleton

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_topic_card_skeleton))

    override fun onBindViewHolder(item: TopicCardSkeleton, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.binding.skeletonPictureView.visibleIf { item.hasPicture }
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val binding = ItemTopicCardSkeletonBinding.bind(view)
    }
}

/** A compact card while its block loads. */
class TopicCompactCardSkeletonAdapterDelegate : AbsListItemAdapterDelegate<TopicCompactCardSkeleton, Any, TopicCompactCardSkeletonAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TopicCompactCardSkeleton

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_topic_card_compact_skeleton))

    override fun onBindViewHolder(item: TopicCompactCardSkeleton, holder: ViewHolder, payloads: MutableList<Any>) = with(holder.binding) {
        skeletonFirstLineView.visibleIf { !item.isNews }
        skeletonTitleView.updateLayoutParams<ConstraintLayout.LayoutParams> {
            matchConstraintPercentWidth = if (item.isNews) 0.92f else 0.8f
        }
        skeletonTitleEndView.visibleIf { item.isNews }
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val binding = ItemTopicCardCompactSkeletonBinding.bind(view)
    }
}

/** The end of the list while its next page loads: two cards in one row. */
class TopicPageSkeletonAdapterDelegate(
        private val hasPictures: Boolean
) : AbsListItemAdapterDelegate<PageSkeletonItem, Any, TopicPageSkeletonAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is PageSkeletonItem

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder =
            ViewHolder(parent.inflate(R.layout.item_topic_page_skeleton)).apply {
                binding.firstSkeletonView.skeletonPictureView.visibleIf { hasPictures }
                binding.secondSkeletonView.skeletonPictureView.visibleIf { hasPictures }
            }

    override fun onBindViewHolder(item: PageSkeletonItem, holder: ViewHolder, payloads: MutableList<Any>) = Unit

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val binding = ItemTopicPageSkeletonBinding.bind(view)
    }
}
