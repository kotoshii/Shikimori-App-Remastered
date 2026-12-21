package com.gnoemes.shikimori.presentation.view.tierlist.fillers

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.presentation.view.base.fragment.BasePaginationView

interface TierlistFillersView : BasePaginationView {

    /** Of all the users, not only of those loaded. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showFillersCount(count: Int)
}
