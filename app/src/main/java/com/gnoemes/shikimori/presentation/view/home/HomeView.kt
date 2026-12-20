package com.gnoemes.shikimori.presentation.view.home

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.SkipStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragmentView

interface HomeView : BaseFragmentView {

    /** Every block's rows in reading order; the list draws again only the rows that changed. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showPage(rows: List<Any>)

    /** Some block did not load again; it keeps what it had. */
    @StateStrategyType(SkipStrategy::class)
    fun showRefreshFailed()
}
