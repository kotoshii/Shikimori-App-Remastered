package com.gnoemes.shikimori.presentation.view.common.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemDetailsActionBinding
import com.gnoemes.shikimori.entity.common.presentation.DetailsAction
import com.gnoemes.shikimori.entity.common.presentation.DetailsActionType
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

class ActionAdapterDelegate(
        private val callback: (DetailsAction) -> Unit
) : AbsListItemAdapterDelegate<DetailsActionType, Any, ActionAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean =
            item is DetailsActionType

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder =
            ViewHolder(parent.inflate(R.layout.item_details_action))

    override fun onBindViewHolder(item: DetailsActionType, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val binding = ItemDetailsActionBinding.bind(view)

        private lateinit var item: DetailsActionType

        init {
            binding.container.onClick { callback.invoke(getClickAction(item)) }
        }

        fun bind(item: DetailsActionType) {
            this.item = item
            with(itemView) {
                val icon = when (item) {
                    DetailsActionType.CHRONOLOGY -> R.drawable.ic_chronology
                    DetailsActionType.DISCUSSION -> R.drawable.ic_comment
                    DetailsActionType.REVIEWS -> R.drawable.ic_reviews
                    DetailsActionType.LINKS -> R.drawable.ic_links
                    DetailsActionType.SIMILAR -> R.drawable.ic_similar
                    DetailsActionType.STATISTIC -> R.drawable.ic_stats
                }

                val text =  when (item) {
                    DetailsActionType.CHRONOLOGY -> R.string.common_chronology
                    DetailsActionType.DISCUSSION -> R.string.common_discussion
                    DetailsActionType.REVIEWS -> R.string.reviews
                    DetailsActionType.LINKS -> R.string.common_links
                    DetailsActionType.SIMILAR -> R.string.common_similar
                    DetailsActionType.STATISTIC -> R.string.common_statistic
                }

                binding.imageView.setImageResource(icon)
                binding.categoryView.setText(text)
            }
        }

        private fun getClickAction(type: DetailsActionType): DetailsAction = when (type) {
            DetailsActionType.CHRONOLOGY -> DetailsAction.Chronology
            DetailsActionType.DISCUSSION -> DetailsAction.Discussion
            DetailsActionType.REVIEWS -> DetailsAction.Reviews
            DetailsActionType.LINKS -> DetailsAction.Links
            DetailsActionType.SIMILAR -> DetailsAction.Similar
            DetailsActionType.STATISTIC -> DetailsAction.Statistic
        }

    }
}