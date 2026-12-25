package com.gnoemes.shikimori.presentation.view.topic.details.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.LayoutRes
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemTopicLinkedBinding
import com.gnoemes.shikimori.databinding.ItemTopicOwnBinding
import com.gnoemes.shikimori.databinding.ItemTopicScoreBinding
import com.gnoemes.shikimori.databinding.ItemTopicScoresBinding
import com.gnoemes.shikimori.databinding.ItemTopicVotesBinding
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextListener
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextState
import com.gnoemes.shikimori.entity.topic.presentation.TopicLinkedRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicOwnRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicPostEndRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicPostPartRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicScoresRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicTagsRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicTitleRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicUserViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicVotesRow
import com.gnoemes.shikimori.presentation.view.common.widget.shikimori.RichTextRenderer
import com.gnoemes.shikimori.presentation.view.common.widget.shikimori.TextQuoter
import com.gnoemes.shikimori.presentation.view.topic.holders.LinkedTitleViewHolder
import com.gnoemes.shikimori.presentation.view.topic.holders.TopicUserViewHolder
import com.gnoemes.shikimori.utils.addTag
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.nameRes
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.onSiteClick
import com.gnoemes.shikimori.utils.setTone
import com.gnoemes.shikimori.utils.setUsable
import com.gnoemes.shikimori.utils.visibleIf
import com.google.android.material.chip.Chip
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/*
 * The post's rows on the topic page (TopicAdapter): its author, its tags, the author's buttons, its title, what it is about, its buttons, a
 * critique's scores and votes, its parts and the line under it. A collection's titles are the catalog's cards.
 */

class TopicAuthorAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val navigationCallback: (Type, Long) -> Unit
) : AbsListItemAdapterDelegate<TopicUserViewModel, Any, TopicAuthorAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TopicUserViewModel

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.layout_topic_user)).also {
        //12 dp over the avatar with its own 8: a comment's author stands closer to what is above
        it.itemView.updatePadding(top = parent.dp(4))
    }

    override fun onBindViewHolder(item: TopicUserViewModel, holder: ViewHolder, payloads: MutableList<Any>) =
            holder.user.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val user = TopicUserViewHolder(view, imageLoader, navigationCallback)
    }
}

/** The kind of the topic, a review's opinion or a grey tag while it loads, then a news's own tags; a tap on them does nothing. */
class TopicTagsAdapterDelegate : AbsListItemAdapterDelegate<TopicTagsRow, Any, TopicTagsAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TopicTagsRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_topic_tags))

    override fun onBindViewHolder(item: TopicTagsRow, holder: ViewHolder, payloads: MutableList<Any>) {
        val group = holder.itemView as ViewGroup
        group.removeAllViews()
        item.tags.forEachIndexed { index, tag ->
            group.addTag(tag)
            if (index == 0 && item.isOpinionLoading) group.addView(group.inflate(R.layout.item_type_tag_skeleton))
        }
        item.plainTags.forEach { tag -> group.addView((group.inflate(R.layout.item_plain_tag) as TextView).apply { text = tag }) }
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view)
}

class TopicTitleAdapterDelegate : AbsListItemAdapterDelegate<TopicTitleRow, Any, TopicTitleAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TopicTitleRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_topic_post_title))

    override fun onBindViewHolder(item: TopicTitleRow, holder: ViewHolder, payloads: MutableList<Any>) {
        (holder.itemView as TextView).text = item.title
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view)
}

/**
 * One top-level part of the post, built when it scrolls in. One renderer serves every part of the post, so they
 * share the zoom gallery and what is opened ([stateOf] gives the post's state, kept by the adapter). [quoter]: «Цитировать»
 * for the words selected in it.
 */
class TopicPostPartAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val textListener: RichTextListener,
        private val quoter: TextQuoter,
        private val stateOf: (RichText) -> RichTextState
) : AbsListItemAdapterDelegate<TopicPostPartRow, Any, TopicPostPartAdapterDelegate.ViewHolder>() {

    private var renderer: RichTextRenderer? = null

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TopicPostPartRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_topic_post_part))

    override fun onBindViewHolder(item: TopicPostPartRow, holder: ViewHolder, payloads: MutableList<Any>) {
        val root = holder.itemView as LinearLayout
        val state = stateOf(item.text)
        val renderer = renderer?.takeIf { it.state === state }
                ?: RichTextRenderer(root.context, imageLoader, textListener, state, quoter).also { renderer = it }
        root.removeAllViews()
        val shown = renderer.renderBlock(item.index, root)
        //the content view's gap between parts, unless the row has one of its own; none for a part that shows nothing,
        //so its row has no height
        val gap = item.gapDp?.let { root.dp(it) } ?: renderer.blockGap
        root.updatePadding(top = if (shown) gap else 0)
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view)
}

class TopicPostEndAdapterDelegate : AbsListItemAdapterDelegate<TopicPostEndRow, Any, TopicPostEndAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TopicPostEndRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_topic_post_end))

    override fun onBindViewHolder(item: TopicPostEndRow, holder: ViewHolder, payloads: MutableList<Any>) =
            holder.itemView.updatePadding(top = holder.itemView.dp(item.gapDp))

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view)
}

/** «Изменить» or «Изменить на сайте», «Удалить»; what is done in the app takes no tap while the topic is being deleted. */
class TopicOwnAdapterDelegate(
        private val onEdit: () -> Unit,
        private val onEditOnSite: () -> Unit,
        private val onDelete: () -> Unit
) : AbsListItemAdapterDelegate<TopicOwnRow, Any, TopicOwnAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TopicOwnRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_topic_own))

    override fun onBindViewHolder(item: TopicOwnRow, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemTopicOwnBinding.bind(view)

        init {
            binding.editView.onClick { onEdit() }
            binding.editOnSiteView.onSiteClick(onEditOnSite)
            binding.deleteView.setTone(view.context.colorAttr(R.attr.colorError))
            binding.deleteView.onClick { onDelete() }
        }

        fun bind(item: TopicOwnRow) {
            binding.editView.visibleIf { item.canEdit }
            binding.editView.setUsable(!item.isBeingDeleted)
            binding.editOnSiteView.visibleIf { item.canEditOnSite }
            binding.deleteView.visibleIf { item.canDelete }
            binding.deleteView.setUsable(!item.isBeingDeleted)
        }
    }
}

/** What the topic is about; a tap opens it. */
class TopicLinkedAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val navigationCallback: (Type, Long) -> Unit
) : AbsListItemAdapterDelegate<TopicLinkedRow, Any, TopicLinkedAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TopicLinkedRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_topic_linked))

    override fun onBindViewHolder(item: TopicLinkedRow, holder: ViewHolder, payloads: MutableList<Any>) = holder.linked.bind(item.linked)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val linked = LinkedTitleViewHolder(ItemTopicLinkedBinding.bind(view).linkedTitleView, imageLoader, navigationCallback)
    }
}

/** A row with one button, [row]: «Открыть на сайте», «Открыть тирлист», «Оценить на сайте» while the votes load. */
class TopicChipAdapterDelegate(
        private val row: Any,
        @LayoutRes private val layout: Int,
        private val onClick: () -> Unit
) : AbsListItemAdapterDelegate<Any, Any, TopicChipAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item === row

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(layout)).also { holder ->
        holder.itemView.findViewById<Chip>(R.id.chipView).onSiteClick(onClick)
    }

    override fun onBindViewHolder(item: Any, holder: ViewHolder, payloads: MutableList<Any>) = Unit

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view)
}

/** The scores a critique's author gave: the overall one, and the others that there are. */
class TopicScoresAdapterDelegate : AbsListItemAdapterDelegate<TopicScoresRow, Any, TopicScoresAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TopicScoresRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_topic_scores))

    override fun onBindViewHolder(item: TopicScoresRow, holder: ViewHolder, payloads: MutableList<Any>) = with(holder.binding) {
        overallLayout.visibleIf { item.overall != null }
        overallView.text = item.overall?.toString()

        scoresLayout.removeAllViews()
        item.scores.forEachIndexed { index, score ->
            with(ItemTopicScoreBinding.inflate(LayoutInflater.from(root.context), scoresLayout, true)) {
                scoreNameView.setText(score.kind.nameRes)
                scoreValueView.text = score.value.toString()
                if (index > 0) root.updateLayoutParams<ViewGroup.MarginLayoutParams> { topMargin = root.dp(2) }
            }
        }
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val binding = ItemTopicScoresBinding.bind(view)
    }
}

class TopicVotesAdapterDelegate(
        private val rateCallback: () -> Unit
) : AbsListItemAdapterDelegate<TopicVotesRow, Any, TopicVotesAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TopicVotesRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_topic_votes))

    override fun onBindViewHolder(item: TopicVotesRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.binding.votesView.votesUpView.text = item.votes.up.toString()
        holder.binding.votesView.votesDownView.text = item.votes.down.toString()
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val binding = ItemTopicVotesBinding.bind(view)

        init {
            binding.rateOnSiteView.onSiteClick(rateCallback)
        }
    }
}
