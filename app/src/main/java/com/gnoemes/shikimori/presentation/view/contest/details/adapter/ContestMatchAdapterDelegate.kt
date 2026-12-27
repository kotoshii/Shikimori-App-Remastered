package com.gnoemes.shikimori.presentation.view.contest.details.adapter

import android.content.Context
import android.content.res.ColorStateList
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemContestMatchBinding
import com.gnoemes.shikimori.databinding.LayoutContestSideBinding
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.contest.domain.ContestOutcome
import com.gnoemes.shikimori.entity.contest.presentation.ContestMatchRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestSideResult
import com.gnoemes.shikimori.entity.contest.presentation.ContestSideViewModel
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.grouped
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.labelRes
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.visibleIf
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** A match: its two sides, one under the other. A tap on a side opens its title or its character. */
class ContestMatchAdapterDelegate(
        private val imageLoader: ImageLoader,
        private val callback: (Type, Long) -> Unit
) : AbsListItemAdapterDelegate<ContestMatchRow, Any, ContestMatchAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ContestMatchRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_contest_match))

    override fun onBindViewHolder(item: ContestMatchRow, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemContestMatchBinding.bind(view)
        private val left = SideHolder(binding.leftView)
        private val right = SideHolder(binding.rightView)

        fun bind(item: ContestMatchRow) {
            left.bind(item.left)
            right.bind(item.right)
            binding.versusView.setText(if (item.isDraw) R.string.contest_draw else R.string.contest_vs)
        }
    }

    private inner class SideHolder(private val binding: LayoutContestSideBinding) {

        private val context = binding.root.context
        private var side: ContestSideViewModel? = null

        init {
            binding.root.onClick { side?.let { callback(it.type, it.id) } }
        }

        fun bind(side: ContestSideViewModel?) {
            this.side = side
            //there is nothing to open without an opponent, nor for a member that the site has deleted
            binding.root.isClickable = side?.name != null

            //the empty place keeps the two names in one line
            binding.pictureCardView.visibility = if (side == null) View.INVISIBLE else View.VISIBLE
            imageLoader.setImageListItem(binding.pictureView, side?.posterUrl)

            binding.nameView.text = when {
                side == null -> context.getString(R.string.contest_no_opponent)
                else -> side.name ?: context.getString(R.string.contest_unknown_member)
            }
            binding.nameView.setTextColor(context.colorAttr(when {
                side == null -> R.attr.colorOnPrimarySecondary
                side.outcome == null -> R.attr.colorOnSurface
                side.outcome == ContestOutcome.WON -> R.attr.colorOnPrimary
                else -> R.attr.colorOnPrimarySecondary
            }))
            binding.winnerView.visibleIf { side?.outcome == ContestOutcome.WON }

            bindResult(side?.result, isWinner = side?.outcome == ContestOutcome.WON)

            val facts = side?.takeIf { it.outcome == null }?.facts(context)
            binding.factsView.text = facts
            binding.factsView.visibleIf { !facts.isNullOrEmpty() }
        }

        private fun bindResult(result: ContestSideResult?, isWinner: Boolean) {
            binding.resultView.visibleIf { result != null }
            if (result == null) return
            binding.percentView.progress = result.percent
            binding.percentView.progressTintList = ColorStateList.valueOf(
                    context.colorAttr(if (isWinner) R.attr.colorSecondary else R.attr.colorOnPrimaryFaint))
            binding.votesView.text = context.getString(R.string.contest_match_result, result.votes.grouped(), result.percent)
            binding.votesView.setTextColor(context.colorAttr(if (isWinner) R.attr.colorOnSurface else R.attr.colorOnPrimarySecondary))
        }
    }

    /** «Фильм · 2025», or a character's other name. */
    private fun ContestSideViewModel.facts(context: Context): String =
            listOfNotNull(kind?.labelRes?.let(context::getString), year?.toString(), originalName).joinToString(" · ")
}
