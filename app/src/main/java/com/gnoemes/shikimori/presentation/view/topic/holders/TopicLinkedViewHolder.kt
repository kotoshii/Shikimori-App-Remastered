package com.gnoemes.shikimori.presentation.view.topic.holders

import android.widget.ImageView
import android.widget.TextView
import com.gnoemes.shikimori.entity.topic.presentation.TopicLinkedViewModel
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.visibleIf

/**
 * The title block of the topic page. With nothing to show every text is cleared, so a reused row keeps
 * nothing from the topic it showed before.
 */
class TopicLinkedViewHolder(
        private val imageView: ImageView,
        private val titleView: TextView,
        private val typeView: TextView,
        private val seasonView: TextView,
        private val statusView: TextView,
        private val imageLoader: ImageLoader
) {

    fun bind(item: TopicLinkedViewModel?) {
        imageView.visibleIf { item != null }
        if (item != null) imageLoader.setImageWithPlaceHolder(imageView, item.imageUrl)

        titleView.text = item?.name
        typeView.text = item?.typeText
        seasonView.text = item?.seasonText
        statusView.text = item?.statusText
    }
}
