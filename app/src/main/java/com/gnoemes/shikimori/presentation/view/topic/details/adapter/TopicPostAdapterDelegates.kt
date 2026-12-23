package com.gnoemes.shikimori.presentation.view.topic.details.adapter

import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemTopicLinkedBinding
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextListener
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextState
import com.gnoemes.shikimori.entity.topic.presentation.TopicLinkedRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicPostEndRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicPostPartRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicTagsRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicTitleRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicUserViewModel
import com.gnoemes.shikimori.presentation.view.common.widget.shikimori.RichTextRenderer
import com.gnoemes.shikimori.presentation.view.common.widget.shikimori.TextQuoter
import com.gnoemes.shikimori.presentation.view.topic.holders.LinkedTitleViewHolder
import com.gnoemes.shikimori.presentation.view.topic.holders.TopicUserViewHolder
import com.gnoemes.shikimori.utils.bindTag
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/*
 * The post's rows on the topic page (TopicAdapter): its author, its tags, its title, what it is about,
 * its parts and the line under it.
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

/** The kind of the topic, then a news's own tags; a tap on them does nothing. */
class TopicTagsAdapterDelegate : AbsListItemAdapterDelegate<TopicTagsRow, Any, TopicTagsAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TopicTagsRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_topic_tags))

    override fun onBindViewHolder(item: TopicTagsRow, holder: ViewHolder, payloads: MutableList<Any>) {
        val group = holder.itemView as ViewGroup
        group.removeAllViews()
        item.tags.forEach { tag -> group.addView((group.inflate(R.layout.item_type_tag) as TextView).apply { bindTag(tag) }) }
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
