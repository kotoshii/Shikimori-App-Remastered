package com.gnoemes.shikimori.presentation.view.settings

import com.arellomobile.mvp.MvpView
import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.app.presentation.UpdateCheckState

interface SettingsInfoView : MvpView {

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showUpdateState(state: UpdateCheckState)
}
