package com.gnoemes.shikimori.presentation.view.contest.details.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemContestRoundBinding
import com.gnoemes.shikimori.entity.contest.domain.ContestRoundState
import com.gnoemes.shikimori.entity.contest.presentation.ContestRoundPart
import com.gnoemes.shikimori.entity.contest.presentation.ContestRoundRow
import com.gnoemes.shikimori.utils.contestDates
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.nameRes
import com.gnoemes.shikimori.utils.onSiteClick
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** A round's name and state; a finished one has «Матчи» and «Рейтинг», the one that goes on the way to vote on the site. */
class ContestRoundAdapterDelegate(
        private val partCallback: (ContestRoundPart) -> Unit,
        private val voteCallback: () -> Unit
) : AbsListItemAdapterDelegate<ContestRoundRow, Any, ContestRoundAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ContestRoundRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_contest_round))

    override fun onBindViewHolder(item: ContestRoundRow, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemContestRoundBinding.bind(view)
        private val context = view.context

        init {
            binding.matchesView.setOnClickListener { partCallback(ContestRoundPart.MATCHES) }
            binding.ratingView.setOnClickListener { partCallback(ContestRoundPart.RATING) }
            binding.voteView.onSiteClick(voteCallback)
        }

        fun bind(item: ContestRoundRow) {
            binding.roundNameView.text = item.name
            binding.roundLineView.text = listOfNotNull(item.dates?.contestDates(), context.getString(item.state.nameRes)).joinToString(" · ")

            binding.voteBlockView.visibleIf { item.state == ContestRoundState.STARTED }

            binding.partsView.visibleIf { item.part != null }
            binding.matchesView.isSelected = item.part == ContestRoundPart.MATCHES
            binding.ratingView.isSelected = item.part == ContestRoundPart.RATING
        }
    }
}
