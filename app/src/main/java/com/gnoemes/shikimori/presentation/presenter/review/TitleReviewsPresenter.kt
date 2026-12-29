package com.gnoemes.shikimori.presentation.presenter.review

import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.data.local.topic.WrittenTopics
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.entity.review.domain.TitleReviewsNavigationData
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.view.review.TitleReviewsView
import javax.inject.Inject

/** «Отзывы» of a title: its tabs, each a list with a presenter of its own ([TitleReviewsTabPresenter]). */
@InjectViewState
class TitleReviewsPresenter @Inject constructor(
        private val writtenTopics: WrittenTopics
) : BaseNetworkPresenter<TitleReviewsView>() {

    lateinit var data: TitleReviewsNavigationData

    //how many times the user had written or changed a review of the title when the page was last on screen
    private var shownWrites = 0

    override fun initData() {
        shownWrites = writtenTopics.reviewWrites(data.title).size
    }

    //back from the form, or from the review's page with a change made there: a new review, or one with another opinion, can be in another tab
    //than the open one (P15-T11 Q10). The tabs load anew by themselves
    override fun onViewReattached() {
        val writes = writtenTopics.reviewWrites(data.title)
        writes.drop(shownWrites).lastOrNull { it != null }?.let(viewState::showWritten)
        shownWrites = writes.size
    }

    /** [opinion]: the open tab's. */
    fun onOpenSite(opinion: ReviewOpinion?) = onOpenWeb(data.siteUrl(opinion))
}
