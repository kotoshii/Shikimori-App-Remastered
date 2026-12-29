package com.gnoemes.shikimori.presentation.view.review

import com.arellomobile.mvp.viewstate.strategy.SkipStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragmentView

/** The page has nothing of its own to load: its tabs do. */
interface TitleReviewsView : BaseFragmentView {

    /** Opens the tab «Все». */
    @StateStrategyType(SkipStrategy::class)
    fun showAll()

    /** The user's review is of this [opinion] now: opens its tab, but not from «Все», which has the review too. */
    @StateStrategyType(SkipStrategy::class)
    fun showMoved(opinion: ReviewOpinion)
}
