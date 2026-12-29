package com.gnoemes.shikimori.presentation.view.review

import com.arellomobile.mvp.viewstate.strategy.SkipStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragmentView

/** The page has nothing of its own to load: its tabs do. */
interface TitleReviewsView : BaseFragmentView {

    /** Opens the tab «Все». */
    @StateStrategyType(SkipStrategy::class)
    fun showAll()
}
