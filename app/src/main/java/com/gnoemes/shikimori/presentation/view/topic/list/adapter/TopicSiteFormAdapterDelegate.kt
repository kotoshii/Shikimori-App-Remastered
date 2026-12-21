package com.gnoemes.shikimori.presentation.view.topic.list.adapter

import android.view.View
import android.view.ViewGroup
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemTopicSiteFormBinding
import com.gnoemes.shikimori.entity.topic.presentation.TopicSiteFormRow
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.gone
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onSiteClick
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** «Написать новость ↗». */
class TopicSiteFormAdapterDelegate(
        private val callback: () -> Unit,
        private val place: Place = Place.LIST
) : AbsListItemAdapterDelegate<TopicSiteFormRow, Any, TopicSiteFormAdapterDelegate.ViewHolder>() {

    enum class Place {
        /** The top of a list, with a line under it. */
        LIST,
        /** The top of a list under a floating search bar: 12 dp from the bar and from the first card. */
        SEARCH,
        /** Under the title of a block of a page. */
        BLOCK
    }

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TopicSiteFormRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_topic_site_form))

    override fun onBindViewHolder(item: TopicSiteFormRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemTopicSiteFormBinding.bind(view)
        private val chip = binding.siteFormView

        init {
            if (place != Place.LIST) {
                binding.siteFormDivider.gone()
                //as high as it is drawn, like the chips of «Каталог», so the gaps are what is seen
                chip.setEnsureMinTouchTargetSize(false)
            }
            when (place) {
                Place.LIST -> Unit
                //the first card has 8 dp of its own over it
                Place.SEARCH -> itemView.updatePadding(top = itemView.dp(12), bottom = itemView.dp(4))
                //the title above has an empty 17 dp under its letters
                Place.BLOCK -> itemView.updatePadding(top = 0, bottom = itemView.dp(16))
            }
        }

        fun bind(item: TopicSiteFormRow) {
            chip.setText(item.name)
            chip.onSiteClick(callback)
        }
    }
}
