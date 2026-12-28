package com.gnoemes.shikimori.presentation.view.clubs.details

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.SkipStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragmentView

interface ClubView : BaseFragmentView {

    /** The whole page in reading order (ClubPageRows.kt). */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showRows(rows: List<Any>)

    /** In the place of the page: the api does not say why it does not show the club. [isGuest]: signing in can open it. */
    fun showUnavailable(isGuest: Boolean)

    @StateStrategyType(SkipStrategy::class)
    fun showRefreshFailed()

    /** The topics are with those that the user ignores. */
    @StateStrategyType(SkipStrategy::class)
    fun showIgnoredTopicsFailed()
}
