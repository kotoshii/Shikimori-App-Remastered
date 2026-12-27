package com.gnoemes.shikimori.presentation.view.contest.details

import androidx.annotation.StringRes
import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.SkipStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragmentView

interface ContestView : BaseFragmentView {

    /** The whole page in reading order (ContestPageRows.kt). */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showRows(rows: List<Any>)

    /** Over the page, which stays as it is. */
    @StateStrategyType(SkipStrategy::class)
    fun showFailure(@StringRes text: Int)
}
