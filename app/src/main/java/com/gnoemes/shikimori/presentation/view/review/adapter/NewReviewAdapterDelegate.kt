package com.gnoemes.shikimori.presentation.view.review.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemNewReviewBinding
import com.gnoemes.shikimori.entity.review.presentation.NewReviewRow
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** «Написать отзыв», or «Продолжить написание отзыва». */
class NewReviewAdapterDelegate(
        private val callback: () -> Unit
) : AbsListItemAdapterDelegate<NewReviewRow, Any, NewReviewAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is NewReviewRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_new_review))

    override fun onBindViewHolder(item: NewReviewRow, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemNewReviewBinding.bind(view)

        init {
            binding.newReviewView.onClick { callback() }
        }

        fun bind(item: NewReviewRow) = binding.newReviewView.setText(if (item.isStarted) R.string.review_continue else R.string.review_write)
    }
}
