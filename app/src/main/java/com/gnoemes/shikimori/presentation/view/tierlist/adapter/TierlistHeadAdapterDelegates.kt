package com.gnoemes.shikimori.presentation.view.tierlist.adapter

import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemTierlistBoardSwitchBinding
import com.gnoemes.shikimori.databinding.ItemTierlistDescriptionBinding
import com.gnoemes.shikimori.databinding.ItemTierlistHeadBinding
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextListener
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextState
import com.gnoemes.shikimori.entity.tierlist.presentation.BoardOwner
import com.gnoemes.shikimori.entity.tierlist.presentation.BoardSwitchRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistDescriptionRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistGuestRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistHeadRow
import com.gnoemes.shikimori.entity.topic.domain.TopicType
import com.gnoemes.shikimori.utils.addTag
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.colorSpan
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.onSiteClick
import com.gnoemes.shikimori.utils.tag
import com.gnoemes.shikimori.utils.tags
import com.gnoemes.shikimori.utils.toViewModel
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/*
 * The rows of a tierlist's page (TierlistAdapter) above its board: the tag, the name, the facts and the buttons; the
 * description; the choice of the board; the line for a guest.
 */

class TierlistHeadAdapterDelegate(
        private val discussionCallback: () -> Unit,
        private val rateCallback: () -> Unit
) : AbsListItemAdapterDelegate<TierlistHeadRow, Any, TierlistHeadAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TierlistHeadRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_tierlist_head))

    override fun onBindViewHolder(item: TierlistHeadRow, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemTierlistHeadBinding.bind(view)
        private val context = view.context

        init {
            binding.discussionView.onClick { discussionCallback() }
            binding.rateOnSiteView.onSiteClick(rateCallback)
        }

        fun bind(item: TierlistHeadRow) {
            binding.tierlistTagsView.removeAllViews()
            (listOfNotNull(TopicType.TIERLIST.tag) + item.marks.tags).forEach { binding.tierlistTagsView.addTag(it.toViewModel(context)) }
            binding.tierlistNameView.text = item.name
            binding.tierlistVotesView.votesUpView.text = item.votes.up.toString()
            binding.tierlistVotesView.votesDownView.text = item.votes.down.toString()
            binding.entriesCountView.text = item.entriesCount.toString()
            binding.editedView.text = item.edited?.let { context.getString(R.string.tierlist_edited, it) }
            binding.editedView.visibleIf { item.edited != null }

            val discussion = context.getString(R.string.common_discussion)
            binding.discussionView.text = if (item.commentsCount == null) discussion
            else "$discussion ".colorSpan(context.colorAttr(R.attr.colorOnSurface))
                    .append(item.commentsCount.toString().colorSpan(context.colorAttr(R.attr.colorOnPrimarySecondary)))
            binding.rateOnSiteView.visibleIf { item.canRate }
        }
    }
}

/** What the user opened in the text stays while the row is off the screen, and while the page's view is made anew. */
class TierlistDescriptionAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val textListener: RichTextListener
) : AbsListItemAdapterDelegate<TierlistDescriptionRow, Any, TierlistDescriptionAdapterDelegate.ViewHolder>() {

    private var state: RichTextState? = null

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TierlistDescriptionRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_tierlist_description))

    override fun onBindViewHolder(item: TierlistDescriptionRow, holder: ViewHolder, payloads: MutableList<Any>) {
        //the same text again is a refresh that brought no change
        val state = state?.takeIf { it.text == item.text } ?: RichTextState(item.text).also { state = it }
        holder.binding.descriptionView.setContentState(state)
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val binding = ItemTierlistDescriptionBinding.bind(view)

        init {
            binding.descriptionView.setup(imageLoader, textListener)
        }
    }
}

class BoardSwitchAdapterDelegate(
        private val callback: (BoardOwner) -> Unit
) : AbsListItemAdapterDelegate<BoardSwitchRow, Any, BoardSwitchAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is BoardSwitchRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_tierlist_board_switch))

    override fun onBindViewHolder(item: BoardSwitchRow, holder: ViewHolder, payloads: MutableList<Any>) {
        holder.binding.myBoardView.isSelected = item.shown == BoardOwner.ME
        holder.binding.authorBoardView.isSelected = item.shown == BoardOwner.AUTHOR
    }

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val binding = ItemTierlistBoardSwitchBinding.bind(view)

        init {
            binding.myBoardView.setOnClickListener { callback(BoardOwner.ME) }
            binding.authorBoardView.setOnClickListener { callback(BoardOwner.AUTHOR) }
        }
    }
}

class TierlistGuestAdapterDelegate : AbsListItemAdapterDelegate<TierlistGuestRow, Any, TierlistGuestAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is TierlistGuestRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_tierlist_guest))

    override fun onBindViewHolder(item: TierlistGuestRow, holder: ViewHolder, payloads: MutableList<Any>) {
        (holder.itemView as TextView).setText(item.text)
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view)
}
