package com.gnoemes.shikimori.presentation.presenter.review

import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.entity.review.domain.TitleReviewsNavigationData
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.view.review.TitleReviewsView
import javax.inject.Inject

/** «Отзывы» of a title: its tabs, each a list with a presenter of its own ([TitleReviewsTabPresenter]). */
@InjectViewState
class TitleReviewsPresenter @Inject constructor() : BaseNetworkPresenter<TitleReviewsView>() {

    lateinit var data: TitleReviewsNavigationData

    /** [opinion]: the open tab's. */
    fun onOpenSite(opinion: ReviewOpinion?) = onOpenWeb(data.siteUrl(opinion))
}
