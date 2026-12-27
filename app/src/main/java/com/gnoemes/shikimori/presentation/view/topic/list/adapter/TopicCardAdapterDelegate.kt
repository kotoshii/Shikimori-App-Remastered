package com.gnoemes.shikimori.presentation.view.topic.list.adapter

import android.view.View
import android.view.ViewGroup
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemTopicCardBinding
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardViewModel
import com.gnoemes.shikimori.presentation.view.topic.holders.AuthorLineViewHolder
import com.gnoemes.shikimori.presentation.view.topic.holders.LinkedTitleViewHolder
import com.gnoemes.shikimori.presentation.view.topic.holders.TopicPreviewViewHolder
import com.gnoemes.shikimori.utils.bindTag
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/**
 * A topic of any kind. A tap opens it, or the contest it is about (`openingContests`), but for a tap on what it is about or on its author, which opens that. An author
 * without an id goes to [nicknameCallback]: only the site's list of tierlists has them.
 * [isCompact]: the lower card of a block of a page (`TopicViewModelConverter.convertCompactCards`).
 */
class TopicCardAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val navigationCallback: (Type, Long) -> Unit,
        private val isCompact: Boolean = false,
        private val nicknameCallback: (String) -> Unit = {}
) : AbsListItemAdapterDelegate<TopicCardViewModel, Any, TopicCardAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TopicCardViewModel

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_topic_card))

    override fun onBindViewHolder(item: TopicCardViewModel, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.bind(item)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemTopicCardBinding.bind(view)

        private val linkedTitle = LinkedTitleViewHolder(binding.linkedTitleView, imageLoader, navigationCallback)
        private val linkedCompact = LinkedTitleViewHolder(binding.linkedCompactView, imageLoader, navigationCallback)
        private val preview = TopicPreviewViewHolder(binding.previewView, imageLoader)
        private val author = AuthorLineViewHolder(binding.authorView, imageLoader, navigationCallback, nicknameCallback)

        private lateinit var item: TopicCardViewModel

        init {
            binding.container.setOnClickListener {
                item.contestId?.let { navigationCallback(Type.CONTEST, it) } ?: navigationCallback(Type.TOPIC, item.id)
            }

            if (isCompact) {
                binding.linesView.updatePadding(top = itemView.dp(10))
                binding.linkedCompactView.root.updateLayoutParams<ViewGroup.MarginLayoutParams> { topMargin = itemView.dp(6) }
                //10 dp above and below its 20
                binding.lastLineView.updateLayoutParams { height = itemView.dp(40) }
            }
        }

        fun bind(item: TopicCardViewModel) {
            this.item = item

            binding.tagView.bindTag(item.tags.getOrNull(0))
            binding.secondTagView.bindTag(item.tags.getOrNull(1))
            binding.thirdTagView.bindTag(item.tags.getOrNull(2))
            binding.forumView.text = item.forum
            binding.forumView.visibleIf { item.forum != null }
            binding.firstLineView.visibleIf { item.tags.isNotEmpty() || item.forum != null }
            binding.firstLineView.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = itemView.dp(when {
                    //the line under it has a gap of its own then
                    isCompact -> if (item.title != null) 4 else 0
                    else -> if (item.title != null) 6 else 8
                })
            }

            binding.titleView.text = item.title
            binding.titleView.maxLines = item.titleLines
            binding.titleView.visibleIf { item.title != null }
            val isInTitlePlace = item.title == null && !isCompact
            linkedTitle.bind(item.linked.takeIf { isInTitlePlace })
            linkedCompact.bind(item.linked.takeUnless { isInTitlePlace })

            preview.bind(item.preview)

            author.bind(item.author, item.createdDate)
            binding.votesView.root.visibleIf { item.votes != null }
            binding.votesView.votesUpView.text = item.votes?.up?.toString()
            binding.votesView.votesDownView.text = item.votes?.down?.toString()
            binding.commentsView.text = item.commentsCount.toString()
        }
    }
}
