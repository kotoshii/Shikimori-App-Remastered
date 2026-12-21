package com.gnoemes.shikimori.presentation.view.tierlist.results

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistResultRow
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragmentView

interface TierlistResultsView : BaseFragmentView {

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showResults(results: List<TierlistResultRow>)
}
