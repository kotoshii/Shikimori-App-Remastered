package com.gnoemes.shikimori.presentation.view.topic.holders

import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.updateLayoutParams
import com.gnoemes.shikimori.databinding.LayoutLinkedTitleBinding
import com.gnoemes.shikimori.databinding.LayoutLinkedTitleCompactBinding
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardLinkedViewModel
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.visibleIf

/**
 * What a topic is about (the design system's LinkedTitle): a title, a character, a person or a club; a tap opens it.
 * Its two sizes are two layouts, so two binding classes, and the views are given one by one.
 */
class LinkedTitleViewHolder private constructor(
        private val view: View,
        private val posterCard: ViewGroup,
        private val posterView: ImageView,
        private val nameView: TextView,
        private val detailsView: TextView,
        private val arrowView: View?,
        private val logoSizeDp: Int,
        //compact: the details follow the name on its line
        private val detailsPrefix: String,
        private val imageLoader: ImageLoader,
        private val navigationCallback: (Type, Long) -> Unit
) {

    constructor(binding: LayoutLinkedTitleBinding, imageLoader: ImageLoader, navigationCallback: (Type, Long) -> Unit) :
            this(binding.root, binding.linkedPosterCard, binding.linkedPosterView, binding.linkedNameView,
                    binding.linkedDetailsView, binding.linkedArrowView, 40, "", imageLoader, navigationCallback)

    constructor(binding: LayoutLinkedTitleCompactBinding, imageLoader: ImageLoader, navigationCallback: (Type, Long) -> Unit) :
            this(binding.root, binding.linkedPosterCard, binding.linkedPosterView, binding.linkedNameView,
                    binding.linkedDetailsView, null, 24, " · ", imageLoader, navigationCallback)

    private val posterWidth = posterCard.layoutParams.width
    private val posterHeight = posterCard.layoutParams.height

    private lateinit var item: TopicCardLinkedViewModel

    init {
        view.setOnClickListener { item.id?.let { navigationCallback(item.type, it) } }
    }

    /** Null hides the block. */
    fun bind(item: TopicCardLinkedViewModel?) {
        view.visibleIf { item != null }
        if (item == null) return
        this.item = item
        view.isClickable = item.id != null
        arrowView?.visibleIf { item.id != null }

        //a club's logo is square
        val isLogo = item.type == Type.CLUB
        posterCard.updateLayoutParams {
            width = if (isLogo) view.dp(logoSizeDp) else posterWidth
            height = if (isLogo) view.dp(logoSizeDp) else posterHeight
        }
        imageLoader.setImageListItem(posterView, item.imageUrl)
        nameView.text = item.name
        detailsView.text = item.details?.let { detailsPrefix + it }
        detailsView.visibleIf { item.details != null }
    }
}
