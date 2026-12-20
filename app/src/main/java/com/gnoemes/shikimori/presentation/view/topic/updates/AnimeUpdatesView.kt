package com.gnoemes.shikimori.presentation.view.topic.updates

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.presentation.view.base.fragment.BasePaginationView

interface AnimeUpdatesView : BasePaginationView {

    /** The check of «Новые эпизоды» in the menu. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showEpisodesChoice(isOn: Boolean)
}
