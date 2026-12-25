package com.gnoemes.shikimori.presentation.view.topic.details.adapter

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.comment.presentation.CommentViewModel
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.BlockErrorRow
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextListener
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextState
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextStates
import com.gnoemes.shikimori.entity.search.presentation.SearchItem
import com.gnoemes.shikimori.entity.topic.presentation.CommentSkeletonRow
import com.gnoemes.shikimori.entity.topic.presentation.NoCommentsRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicBlock
import com.gnoemes.shikimori.entity.topic.presentation.TopicGroupsRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicLinkedSkeletonRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicOpenSiteRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicOpenTierlistRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicPostPartRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicSkeletonRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicVotesSkeletonRow
import com.gnoemes.shikimori.presentation.view.common.adapter.BaseAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.BlockErrorAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.adapter.LayoutRowAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.widget.shikimori.TextQuoter
import com.gnoemes.shikimori.presentation.view.search.adapter.CatalogCardLook
import com.gnoemes.shikimori.presentation.view.search.adapter.SearchItemAdapterDelegate
import com.gnoemes.shikimori.utils.images.ImageLoader

/**
 * The whole topic page as one list, in reading order: the post (author, tags, the author's buttons, title, what it is about, its parts),
 * then the comments' header, «Загрузить ещё» or what stands in its place, and the comments, oldest first. Only the rows on
 * screen are built; until P8-T4 the comments were a list inside a scroll view, which built every row at once.
 * The rows: TopicPageRows.kt.
 *
 * @param canQuote the page has an input, so the words selected in its texts can be quoted there: [onCommentQuoted], [onPostQuoted]
 */
class TopicAdapter(
        imageLoader: ImageLoader,
        navigationCallback: (Type, Long) -> Unit,
        textListener: RichTextListener,
        onEdit: () -> Unit,
        onEditOnSite: () -> Unit,
        onDelete: () -> Unit,
        onOpenSite: () -> Unit,
        onTierlistClicked: () -> Unit,
        onGroupClicked: (Int) -> Unit,
        onNoteClicked: (SearchItem) -> Unit,
        onMoreClicked: () -> Unit,
        onRetryBlock: (TopicBlock) -> Unit,
        onCommentClicked: (CommentViewModel) -> Unit,
        hasActions: (CommentViewModel) -> Boolean,
        onMarkClicked: (CommentViewModel) -> Unit,
        canQuote: () -> Boolean,
        onCommentQuoted: (CommentViewModel, String) -> Unit,
        onPostQuoted: (String) -> Unit
) : BaseAdapter<Any>() {

    //what the user opened in each text, for as long as this adapter lives
    private val commentStates = RichTextStates()
    private var shownPostState: RichTextState? = null

    //a collection's titles
    private val posters = SearchItemAdapterDelegate(imageLoader, navigationCallback, onNoteClicked = onNoteClicked)

    private val comments = CommentAdapterDelegate(imageLoader, navigationCallback, textListener, ::commentState, onCommentClicked, hasActions, onMarkClicked,
            canQuote, onCommentQuoted)

    /** The sizes on a collection's posters, for the width they have on this screen; set before the list is shown. */
    var posterLook: CatalogCardLook by posters::look

    /** Which comments are folded on this screen; set before the list is shown. */
    var commentFold: CommentFold by comments::fold

    init {
        delegatesManager.apply {
            addDelegate(LayoutRowAdapterDelegate(TopicSkeletonRow, R.layout.item_topic_skeleton))
            addDelegate(TopicAuthorAdapterDelegate(imageLoader, navigationCallback))
            addDelegate(TopicTagsAdapterDelegate())
            addDelegate(TopicOwnAdapterDelegate(onEdit, onEditOnSite, onDelete))
            addDelegate(TopicTitleAdapterDelegate())
            addDelegate(TopicLinkedAdapterDelegate(imageLoader, navigationCallback))
            addDelegate(LayoutRowAdapterDelegate(TopicLinkedSkeletonRow, R.layout.item_topic_linked_skeleton))
            addDelegate(TopicChipAdapterDelegate(TopicOpenSiteRow, R.layout.item_topic_open_site, onOpenSite))
            addDelegate(TopicChipAdapterDelegate(TopicOpenTierlistRow, R.layout.item_topic_open_tierlist, onTierlistClicked))
            addDelegate(TopicScoresAdapterDelegate())
            addDelegate(TopicVotesAdapterDelegate(onOpenSite))
            addDelegate(TopicChipAdapterDelegate(TopicVotesSkeletonRow, R.layout.item_topic_votes_skeleton, onOpenSite))
            addDelegate(TopicPostPartAdapterDelegate(imageLoader, textListener, TextQuoter(canQuote, onPostQuoted), ::postState))
            addDelegate(TopicGroupsAdapterDelegate(onGroupClicked))
            addDelegate(posters)
            addDelegate(TopicPostEndAdapterDelegate())
            addDelegate(CommentsHeaderAdapterDelegate())
            addDelegate(CommentsMoreAdapterDelegate(onMoreClicked))
            addDelegate(BlockErrorAdapterDelegate(onRetryBlock))
            addDelegate(LayoutRowAdapterDelegate(CommentSkeletonRow, R.layout.item_comment_skeleton))
            addDelegate(LayoutRowAdapterDelegate(NoCommentsRow, R.layout.item_no_comments))
            addDelegate(CommentSendingAdapterDelegate(imageLoader))
            addDelegate(comments)
        }
    }

    //a state belongs to one text: a text read again (another instance) starts closed
    private fun postState(text: RichText): RichTextState =
            shownPostState?.takeIf { it.text === text } ?: RichTextState(text).also { shownPostState = it }

    private fun commentState(comment: CommentViewModel): RichTextState = commentStates.of(comment.id, comment.content)

    /** A collection's poster takes one column, any other row the whole width. */
    fun isPoster(position: Int): Boolean = items.getOrNull(position) is SearchItem

    /** Whether posters stand further from the row at [position]: a text or the tabs, not the name of their group. */
    fun isApartFromPosters(position: Int): Boolean =
            items.getOrNull(position).let { (it is TopicPostPartRow && !it.isHeading) || it is TopicGroupsRow }

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean = when {
        oldItem is CommentViewModel && newItem is CommentViewModel -> oldItem.id == newItem.id
        oldItem is TopicPostPartRow && newItem is TopicPostPartRow -> oldItem.index == newItem.index
        oldItem is SearchItem && newItem is SearchItem -> oldItem.id == newItem.id && oldItem.type == newItem.type
        oldItem is BlockErrorRow<*> && newItem is BlockErrorRow<*> -> oldItem.block == newItem.block
        //every other row is one of a kind, or like the others of its kind
        else -> oldItem.javaClass == newItem.javaClass
    }

    //the same instances while nothing changed, so mostly an identity check, not a deep compare of texts
    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}
