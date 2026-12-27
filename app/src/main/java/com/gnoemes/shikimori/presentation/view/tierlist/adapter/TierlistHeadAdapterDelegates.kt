package com.gnoemes.shikimori.presentation.view.tierlist.adapter

import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemTierlistBoardSwitchBinding
import com.gnoemes.shikimori.databinding.ItemTierlistHeadBinding
import com.gnoemes.shikimori.entity.tierlist.presentation.BoardOwner
import com.gnoemes.shikimori.entity.tierlist.presentation.BoardSwitchRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistGuestRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistHeadRow
import com.gnoemes.shikimori.entity.topic.domain.TopicType
import com.gnoemes.shikimori.utils.addTag
import com.gnoemes.shikimori.utils.bindDiscussion
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.onSiteClick
import com.gnoemes.shikimori.utils.tag
import com.gnoemes.shikimori.utils.tags
import com.gnoemes.shikimori.utils.toViewModel
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/*
 * The rows of a tierlist's page (TierlistAdapter) above its board, but for its description: the tag, the name, the facts and
 * the buttons; the choice of the board; the line for a guest.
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

            binding.discussionView.bindDiscussion(item.commentsCount)
            binding.rateOnSiteView.visibleIf { item.canRate }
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
