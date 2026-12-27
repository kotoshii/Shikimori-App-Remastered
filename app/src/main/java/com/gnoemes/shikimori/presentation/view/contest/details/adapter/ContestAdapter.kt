package com.gnoemes.shikimori.presentation.view.contest.details.adapter

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichTextListener
import com.gnoemes.shikimori.entity.contest.presentation.ContestHeadSkeletonRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestMatchRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestPlaceRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestRoundPart
import com.gnoemes.shikimori.entity.contest.presentation.ContestRoundSkeletonRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestSitePage
import com.gnoemes.shikimori.entity.contest.presentation.ContestStandingsSkeletonRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestTab
import com.gnoemes.shikimori.entity.contest.presentation.ContestTabsRow
import com.gnoemes.shikimori.presentation.view.common.adapter.BaseAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.DescriptionAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.adapter.LayoutRowAdapterDelegate
import com.gnoemes.shikimori.presentation.view.common.adapter.ListDividerAdapterDelegate
import com.gnoemes.shikimori.utils.images.ImageLoader

/** The whole page of a contest as one list, in reading order: the rows of ContestPageRows.kt. */
class ContestAdapter(
        imageLoader: ImageLoader,
        navigationCallback: (Type, Long) -> Unit,
        textListener: RichTextListener,
        discussionCallback: () -> Unit,
        sitePageCallback: (ContestSitePage) -> Unit,
        tabCallback: (ContestTab) -> Unit,
        partCallback: (ContestRoundPart) -> Unit,
        voteCallback: () -> Unit
) : BaseAdapter<Any>() {

    private val tabsDelegate = ContestTabsAdapterDelegate(tabCallback)

    init {
        delegatesManager.apply {
            addDelegate(LayoutRowAdapterDelegate(ContestHeadSkeletonRow, R.layout.item_contest_head_skeleton))
            addDelegate(LayoutRowAdapterDelegate(ContestStandingsSkeletonRow, R.layout.item_contest_standings_skeleton))
            addDelegate(LayoutRowAdapterDelegate(ContestRoundSkeletonRow, R.layout.item_contest_round_skeleton))
            addDelegate(ContestHeadAdapterDelegate(discussionCallback, sitePageCallback))
            addDelegate(DescriptionAdapterDelegate(R.layout.item_contest_description, imageLoader, textListener))
            addDelegate(ListDividerAdapterDelegate(R.layout.item_contest_divider))
            addDelegate(tabsDelegate)
            addDelegate(ContestNoteAdapterDelegate())
            addDelegate(ContestPlaceAdapterDelegate(imageLoader, navigationCallback))
            addDelegate(ContestRoundAdapterDelegate(partCallback, voteCallback))
            addDelegate(ContestMatchAdapterDelegate(imageLoader, navigationCallback))
            addDelegate(ContestEmptyAdapterDelegate())
        }
    }

    /** Where the chips of the rounds are; -1 without them. */
    val tabsPosition: Int
        get() = items.indexOfFirst { it is ContestTabsRow }

    /** The copy of the chips under the toolbar; null when the page's view goes. */
    fun setPinnedTabs(view: ContestTabsView?) {
        tabsDelegate.pinnedView = view
    }

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean = when {
        oldItem is ContestPlaceRow && newItem is ContestPlaceRow -> oldItem.id == newItem.id
        oldItem is ContestMatchRow && newItem is ContestMatchRow -> oldItem.id == newItem.id
        //every other row is one of a kind
        else -> oldItem.javaClass == newItem.javaClass
    }

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}
