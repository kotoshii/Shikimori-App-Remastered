package com.gnoemes.shikimori.presentation.view.base.fragment

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.OneExecutionStateStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType

interface BaseSearchListView : BasePaginationView {

    /** The search field's text (`TypedSearch`). */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showQuery(query: String)

    /** The bar back, if it has slid away: another list starts at its top. */
    @StateStrategyType(OneExecutionStateStrategy::class)
    fun showSearchBar()

    /** The strip that says that the site no longer knows the user's login; a list without one never asks for it. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showSiteLogin(show: Boolean)
}
