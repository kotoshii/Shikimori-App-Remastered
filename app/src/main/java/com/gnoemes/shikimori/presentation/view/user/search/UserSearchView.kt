package com.gnoemes.shikimori.presentation.view.user.search

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.SkipStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseSearchListView

interface UserSearchView : BaseSearchListView {

    /** Whether the empty view says what to type, or that nothing was found. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showHint(show: Boolean)

    /** The cursor in the field, and the keyboard. */
    @StateStrategyType(SkipStrategy::class)
    fun focusSearch()
}
