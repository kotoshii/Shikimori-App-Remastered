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
import com.gnoemes.shikimori.utils.onClick
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** «Написать новость ↗», at the top of a list, or under the title of a block of a page ([isInBlock]). */
class TopicSiteFormAdapterDelegate(
        private val callback: () -> Unit,
        private val isInBlock: Boolean = false
) : AbsListItemAdapterDelegate<TopicSiteFormRow, Any, TopicSiteFormAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TopicSiteFormRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_topic_site_form))

    override fun onBindViewHolder(item: TopicSiteFormRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemTopicSiteFormBinding.bind(view)
        private val chip = binding.siteFormView

        init {
            if (isInBlock) {
                binding.siteFormDivider.gone()
                //as high as it is drawn, like the chips of «Каталог»: the title above has an empty 17 dp under its letters
                chip.setEnsureMinTouchTargetSize(false)
                itemView.updatePadding(top = 0, bottom = itemView.dp(16))
            }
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
