package com.gnoemes.shikimori.presentation.view.topic.details.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemCommentSendingBinding
import com.gnoemes.shikimori.databinding.ItemCommentsHeaderBinding
import com.gnoemes.shikimori.databinding.ItemCommentsMoreBinding
import com.gnoemes.shikimori.entity.topic.presentation.CommentSendingRow
import com.gnoemes.shikimori.entity.topic.presentation.CommentsHeaderRow
import com.gnoemes.shikimori.entity.topic.presentation.CommentsMoreRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicUserViewModel
import com.gnoemes.shikimori.presentation.view.topic.holders.TopicUserViewHolder
import com.gnoemes.shikimori.utils.grouped
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/*
 * The rows around the comments on the topic page (TopicAdapter): «Комментарии» with their number, «Загрузить ещё», and the
 * user's own comment on its way.
 */

class CommentsHeaderAdapterDelegate : AbsListItemAdapterDelegate<CommentsHeaderRow, Any, CommentsHeaderAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is CommentsHeaderRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_comments_header))

    override fun onBindViewHolder(item: CommentsHeaderRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.binding.commentsCountView.visibleIf { item.count > 0 }
        holder.binding.commentsCountView.text = item.count.grouped()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val binding = ItemCommentsHeaderBinding.bind(view)
    }
}

/** The user's own comment on its way: a tap does nothing with it yet. */
class CommentSendingAdapterDelegate(
        private val imageLoader: ImageLoader
) : AbsListItemAdapterDelegate<CommentSendingRow, Any, CommentSendingAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is CommentSendingRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_comment_sending))

    override fun onBindViewHolder(item: CommentSendingRow, holder: ViewHolder, payloads: MutableList<Any>) =
            holder.user.bind(TopicUserViewModel(item.user, holder.itemView.context.getString(R.string.comment_sending)))

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val user = TopicUserViewHolder(ItemCommentSendingBinding.bind(view).userLayout.root, imageLoader)
    }
}

/** «Загрузить ещё …»: a tap asks for the next page of older comments, which come under it. */
class CommentsMoreAdapterDelegate(
        private val onClick: () -> Unit
) : AbsListItemAdapterDelegate<CommentsMoreRow, Any, CommentsMoreAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is CommentsMoreRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder =
            ViewHolder(parent.inflate(R.layout.item_comments_more)).also { it.binding.commentsMoreButton.setOnClickListener { onClick() } }

    override fun onBindViewHolder(item: CommentsMoreRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.binding.commentsMoreButton.text = if (item.isLoading) "" else item.text
        holder.binding.commentsMoreButton.isClickable = !item.isLoading
        holder.binding.commentsMoreLoading.visibleIf { item.isLoading }
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val binding = ItemCommentsMoreBinding.bind(view)
    }
}
