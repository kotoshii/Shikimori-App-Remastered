package com.gnoemes.shikimori.presentation.view.home

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.SkipStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.home.domain.HomeSettings
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragmentView

interface HomeView : BaseFragmentView {

    /** Every block's rows in reading order; the list draws again only the rows that changed. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showPage(rows: List<Any>)

    /** The toolbar's second line, «Обновлено 20:40»; null while the page has not loaded whole. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showUpdateTime(time: String?)

    @StateStrategyType(SkipStrategy::class)
    fun showSettingsSheet(settings: HomeSettings)

    /** Some block did not load again; it keeps what it had. */
    @StateStrategyType(SkipStrategy::class)
    fun showRefreshFailed()

    /** The topics that the user ignores are among the others. */
    @StateStrategyType(SkipStrategy::class)
    fun showIgnoredTopicsFailed()
}
