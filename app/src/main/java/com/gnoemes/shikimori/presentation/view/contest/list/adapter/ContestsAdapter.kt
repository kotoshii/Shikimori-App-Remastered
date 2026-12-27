package com.gnoemes.shikimori.presentation.view.contest.list.adapter

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.common.presentation.PageSkeletonItem
import com.gnoemes.shikimori.entity.contest.domain.Contest
import com.gnoemes.shikimori.entity.contest.presentation.ContestDraftRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestGroupSkeleton
import com.gnoemes.shikimori.entity.contest.presentation.ContestRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestSkeleton
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.LayoutRowAdapterDelegate

class ContestsAdapter(contestCallback: (Contest) -> Unit, proposalsCallback: () -> Unit) : BasePaginationAdapter() {

    override val pageLoadingRow: Any = PageSkeletonItem

    init {
        delegatesManager.apply {
            addDelegate(ContestProposalsAdapterDelegate(proposalsCallback))
            addDelegate(ContestGroupAdapterDelegate())
            addDelegate(ContestAdapterDelegate(contestCallback))
            addDelegate(ContestDraftAdapterDelegate())
            addDelegate(LayoutRowAdapterDelegate(ContestGroupSkeleton, R.layout.item_contest_group_skeleton))
            addDelegate(LayoutRowAdapterDelegate(ContestSkeleton, R.layout.item_contest_skeleton))
            addDelegate(LayoutRowAdapterDelegate(PageSkeletonItem, R.layout.item_contest_page_skeleton))
        }
    }

    override fun areItemsTheSame(oldItem: Any, newItem: Any): Boolean = when {
        oldItem is ContestRow && newItem is ContestRow -> oldItem.contest.id == newItem.contest.id
        oldItem is ContestDraftRow && newItem is ContestDraftRow -> oldItem.id == newItem.id
        else -> oldItem == newItem
    }

    override fun areContentsTheSame(oldItem: Any, newItem: Any): Boolean = oldItem == newItem
}
