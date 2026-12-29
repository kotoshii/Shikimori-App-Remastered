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

    //how many reviews of the title the user had written when the page was last on screen
    private var shownWritten = 0

    override fun initData() {
        shownWritten = writtenTopics.reviews(data.title)
    }

    //back from the form: a new review is the first of all of them, whatever its opinion. The tabs load anew by themselves
    override fun onViewReattached() {
        val written = writtenTopics.reviews(data.title)
        if (written == shownWritten) return
        shownWritten = written
        viewState.showAll()
    }

    /** [opinion]: the open tab's. */
    fun onOpenSite(opinion: ReviewOpinion?) = onOpenWeb(data.siteUrl(opinion))
}
