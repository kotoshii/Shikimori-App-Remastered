package com.gnoemes.shikimori.presentation.view.topic.list.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemTopicSiteFormBinding
import com.gnoemes.shikimori.entity.topic.presentation.TopicSiteFormRow
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** «Написать новость ↗». */
class TopicSiteFormAdapterDelegate(
        private val callback: () -> Unit
) : AbsListItemAdapterDelegate<TopicSiteFormRow, Any, TopicSiteFormAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TopicSiteFormRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_topic_site_form))

    override fun onBindViewHolder(item: TopicSiteFormRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val chip = ItemTopicSiteFormBinding.bind(view).siteFormView

        init {
            chip.onClick { callback() }
            //the ↗ is the chip's close icon, which has a listener of its own
            chip.setOnCloseIconClickListener { chip.performClick() }
        }

        fun bind(item: TopicSiteFormRow) {
            chip.setText(item.name)
            //TalkBack reads the close icon as «Remove …» otherwise
            chip.closeIconContentDescription = chip.text
        }
    }
}
