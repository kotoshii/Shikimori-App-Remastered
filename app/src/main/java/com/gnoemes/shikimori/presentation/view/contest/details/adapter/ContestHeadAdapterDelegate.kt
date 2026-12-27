package com.gnoemes.shikimori.presentation.view.contest.details.adapter

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.ItemContestHeadBinding
import com.gnoemes.shikimori.entity.contest.domain.ContestGroup
import com.gnoemes.shikimori.entity.contest.presentation.ContestDiscussion
import com.gnoemes.shikimori.entity.contest.presentation.ContestHeadRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestSitePage
import com.gnoemes.shikimori.utils.bindDiscussion
import com.gnoemes.shikimori.utils.bindTag
import com.gnoemes.shikimori.utils.datesLabel
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.inflate
import com.gnoemes.shikimori.utils.nameRes
import com.gnoemes.shikimori.utils.onClick
import com.gnoemes.shikimori.utils.onSiteClick
import com.gnoemes.shikimori.utils.tag
import com.gnoemes.shikimori.utils.toViewModel
import com.gnoemes.shikimori.utils.visibleIf
import com.google.android.material.chip.Chip
import com.hannesdorfmann.adapterdelegates4.AbsListItemAdapterDelegate

/** The top of a contest's page: its name, its facts, and the buttons to its topic and to the site. */
class ContestHeadAdapterDelegate(
        private val discussionCallback: () -> Unit,
        private val sitePageCallback: (ContestSitePage) -> Unit
) : AbsListItemAdapterDelegate<ContestHeadRow, Any, ContestHeadAdapterDelegate.ViewHolder>() {

    override fun isForViewType(item: Any, items: MutableList<Any>, position: Int): Boolean = item is ContestHeadRow

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder = ViewHolder(parent.inflate(R.layout.item_contest_head))

    override fun onBindViewHolder(item: ContestHeadRow, holder: ViewHolder, payloads: MutableList<Any>) = holder.bind(item)

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val binding = ItemContestHeadBinding.bind(view)
        private val context = view.context

        init {
            binding.discussionView.onClick { discussionCallback() }
        }

        fun bind(item: ContestHeadRow) {
            binding.nameView.text = item.contest.name
            binding.stateView.bindTag(item.group?.tag?.toViewModel(context))
            binding.datesView.text = item.dates(context)
            binding.factsView.text = item.facts(context)

            showDiscussion(item.discussion)
            //alone it is a site chip, beside the app's own one it takes that one's look
            bindSitePage(binding.siteView, item.sitePage.takeIf { item.discussion == null })
            bindSitePage(binding.externalView, item.sitePage.takeIf { item.discussion != null })

            val hasChips = item.discussion != null || item.sitePage != null
            binding.chipsView.visibleIf { hasChips }
            //a chip has 8 dp of its own under what it draws
            binding.root.updatePadding(bottom = if (hasChips) 0 else itemView.dp(8))
        }

        private fun showDiscussion(discussion: ContestDiscussion?) = with(binding.discussionView) {
            visibleIf { discussion != null }
            isEnabled = discussion != ContestDiscussion.Loading
            if (discussion == ContestDiscussion.Loading) setText(R.string.comments_more_loading)
            else bindDiscussion((discussion as? ContestDiscussion.Loaded)?.commentsCount)
        }

        private fun bindSitePage(chip: Chip, page: ContestSitePage?) {
            chip.visibleIf { page != null }
            if (page == null) return
            chip.setText(page.nameRes)
            chip.onSiteClick { sitePageCallback(page) }
        }
    }

    /** «с 04.10.2026 · раунд 3 из 8». */
    private fun ContestHeadRow.dates(context: Context): String = listOfNotNull(
            contest.datesLabel(context, group),
            if (group == ContestGroup.RUNNING && currentRound != null && lastRound != null)
                context.getString(R.string.contest_round_of, currentRound, lastRound) else null
    ).joinToString(" · ")

    /** «Аниме · Швейцарская система · 32 участника · 8 раундов»; before the start there are no members and no rounds yet. */
    private fun ContestHeadRow.facts(context: Context): String = listOfNotNull(
            contest.memberType?.let { context.getString(it.nameRes) },
            contest.system?.let { context.getString(it.nameRes) },
            if (membersCount > 0) context.resources.getQuantityString(R.plurals.contest_members, membersCount, membersCount) else null,
            if (roundsCount > 0) context.resources.getQuantityString(R.plurals.contest_rounds, roundsCount, roundsCount) else null
    ).joinToString(" · ")
}
