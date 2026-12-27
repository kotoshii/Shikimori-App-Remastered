package com.gnoemes.shikimori.presentation.presenter.contest

import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.domain.contest.ContestInteractor
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.Screens
import com.gnoemes.shikimori.entity.common.presentation.SkeletonItem
import com.gnoemes.shikimori.entity.contest.domain.Contest
import com.gnoemes.shikimori.entity.contest.domain.ContestNavigationData
import com.gnoemes.shikimori.entity.contest.presentation.ContestGroupSkeleton
import com.gnoemes.shikimori.entity.contest.presentation.ContestProposalsRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestSkeleton
import com.gnoemes.shikimori.presentation.presenter.base.SitePaginationPresenter
import com.gnoemes.shikimori.presentation.presenter.contest.converter.ContestRowsConverter
import com.gnoemes.shikimori.presentation.view.contest.list.ContestsView
import com.gnoemes.shikimori.utils.appendHostIfNeed
import io.reactivex.Single
import org.joda.time.LocalDate
import javax.inject.Inject

/** «Турниры»: every contest of the site, in the site's groups. The same for a guest and for a signed-in user. */
@InjectViewState
class ContestsPresenter @Inject constructor(
        private val interactor: ContestInteractor,
        private val converter: ContestRowsConverter
) : SitePaginationPresenter<Contest, ContestsView>() {

    //it shows only the topic's title, so it waits for nothing
    override val headerRows: List<Any> = listOf(ContestProposalsRow)

    override val firstLoadRows: List<SkeletonItem> = listOf(ContestGroupSkeleton) + List(FIRST_LOAD_ROWS) { ContestSkeleton }

    override fun loadPage(page: Int): Single<Page<Contest>> = interactor.getContests(page)

    //the groups are made of all the pages: one that goes on to the next page is not named twice
    override fun showData(show: Boolean, data: List<Contest>) {
        if (show) {
            viewState.showData(headerRows + converter.convert(data, LocalDate.now()))
            viewState.hideNetworkView()
        }
        viewState.showContent(show)
    }

    fun onContestClicked(contest: Contest) = router.navigateTo(Screens.CONTEST, ContestNavigationData(contest))

    fun onProposalsClicked() = onTopicClicked(PROPOSALS_TOPIC)

    fun onOpenSite() = onOpenWeb("/contests".appendHostIfNeed())

    private companion object {
        const val FIRST_LOAD_ROWS = 9
        /** The site has the topic's id in its code too (`Topic::TOPIC_IDS`). */
        const val PROPOSALS_TOPIC = 212657L
    }
}
