package com.gnoemes.shikimori.presentation.view.base.fragment

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.presentation.presenter.common.AddToEndSingleTagStrategy

//moxy can't work with generic views :(
interface BasePaginationView : BaseFragmentView {

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showData(data: List<Any>)

    //the four are states of the list's one end row (the next page's spinner, or the failed line for a page that
    //failed): one tag, so a rebuilt view gets only the last. The spinner's pair was replayed call by call, every
    //call since the presenter started (SPEC §5.7)
    @StateStrategyType(AddToEndSingleTagStrategy::class, tag = "pageEnd")
    fun showPageLoading()

    @StateStrategyType(AddToEndSingleTagStrategy::class, tag = "pageEnd")
    fun hidePageLoading()

    @StateStrategyType(AddToEndSingleTagStrategy::class, tag = "pageEnd")
    fun showPageError()

    @StateStrategyType(AddToEndSingleTagStrategy::class, tag = "pageEnd")
    fun hidePageError()

    fun onAllData()

    /** Its owner's «Могут видеть мой список» hides the list from the viewer; [guest]: signed out. */
    fun showHiddenListView(guest: Boolean)

}