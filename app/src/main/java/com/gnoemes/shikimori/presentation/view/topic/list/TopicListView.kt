package com.gnoemes.shikimori.presentation.view.topic.list

import androidx.annotation.StringRes
import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.presentation.view.base.fragment.BasePaginationView

interface TopicListView : BasePaginationView {

    /** What a list says in place of «Здесь пока нет топиков». */
    fun setEmptyText(@StringRes text: Int)

    /** The strip that says why the 18+ tierlists have no names: the site no longer knows the user's login. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showSiteLogin(show: Boolean)
}
