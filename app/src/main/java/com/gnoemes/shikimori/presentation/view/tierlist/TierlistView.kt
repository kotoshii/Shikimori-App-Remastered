package com.gnoemes.shikimori.presentation.view.tierlist

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.SkipStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragmentView

interface TierlistView : BaseFragmentView {

    /** The whole page in reading order (TierlistPageRows.kt), its tiers and pool not cut into lines yet. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showRows(rows: List<Any>)

    /** «Тирлисты автора» in the menu: only once the author is known. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showAuthorLists(show: Boolean)

    /**
     * In the place of the page: the tierlist is gone, or it is 18+ and the site does not show it to this user. [canSignIn]: the
     * user is signed in to the app, and a new sign-in on the site can open it.
     */
    fun showUnavailable(isCensored: Boolean, canSignIn: Boolean)

    @StateStrategyType(SkipStrategy::class)
    fun showRefreshFailed()
}
