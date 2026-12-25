package com.gnoemes.shikimori.presentation.view.update

import com.arellomobile.mvp.MvpView
import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.app.presentation.ChangelogState

interface ChangelogView : MvpView {

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showChangelog(state: ChangelogState)
}
