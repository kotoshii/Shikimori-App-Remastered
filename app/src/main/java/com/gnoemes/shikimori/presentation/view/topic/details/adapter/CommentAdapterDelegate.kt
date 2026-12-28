package com.gnoemes.shikimori.presentation.view.topic.details.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemCommentBinding
import com.gnoemes.shikimori.entity.comment.presentation.CommentViewModel
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextListener
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextState
import com.gnoemes.shikimori.presentation.view.common.widget.shikimori.TextQuoter
import com.gnoemes.shikimori.presentation.view.topic.holders.TopicUserViewHolder
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/**
 * A comment on the topic page; [stateOf] gives what the user opened in it, kept by the list (TopicAdapter). A tap on its plain
 * words or empty space is [onCommentClicked]; on a cut text it opens the text, as everywhere (P15-T1 Q63, Q64). One on its
 * «оффтоп» is [onMarkClicked].
 *
 * What the user can do with a comment is left out for a page that only shows some, as a club's: a tap is seen there and does nothing.
 */
class CommentAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val navigationCallback: (Type, Long) -> Unit,
        private val textListener: RichTextListener,
        private val stateOf: (CommentViewModel) -> RichTextState,
        private val onCommentClicked: (CommentViewModel) -> Unit = {},
        private val hasActions: (CommentViewModel) -> Boolean = { true },
        private val onMarkClicked: ((CommentViewModel) -> Unit)? = null,
        private val canQuote: () -> Boolean = { false },
        private val onCommentQuoted: (CommentViewModel, String) -> Unit = { _, _ -> }
) : AbsListItemAdapterDelegate<CommentViewModel, Any, CommentAdapterDelegate.ViewHolder>() {

    private companion object {
        /** As item_comment_sending: both wait for the server. */
        const val FADED = 0.6f
    }

    /** For the screen the list is on; set before the list is shown. */
    var fold = CommentFold(screenHeightDp = 0)

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean =
            item is CommentViewModel

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder =
            ViewHolder(parent.inflate(R.layout.item_comment))

    override fun onBindViewHolder(item: CommentViewModel, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val binding = ItemCommentBinding.bind(view)

        private lateinit var item: CommentViewModel

        private val userHolder by lazy {
            TopicUserViewHolder(binding.userLayout.root, imageLoader, navigationCallback, onMarkClicked?.let { click -> { click(item) } })
        }

        init {
            binding.contentView.setup(imageLoader, textListener, TextQuoter(canQuote) { onCommentQuoted(item, it) })
            binding.contentView.setFold(over = view.dp(fold.overDp), cut = view.dp(fold.cutDp))
            binding.root.onFreeTap = { onCommentClicked(item) }
            binding.root.hasFreeTap = { hasActions(item) }
        }

        fun bind(item: CommentViewModel) {
            this.item = item
            binding.root.alpha = if (item.isBeingDeleted) FADED else 1f
            userHolder.bind(item.userData)
            binding.contentView.setContentState(stateOf(item))

        }


    }
}