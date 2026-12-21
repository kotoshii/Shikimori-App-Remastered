package com.gnoemes.shikimori.presentation.presenter.tierlist

import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistResultsNavigationData
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.view.tierlist.results.TierlistResultsView
import javax.inject.Inject

/** «Топ участников» in full: what the tierlist's page has loaded, so there is no request. */
@InjectViewState
class TierlistResultsPresenter @Inject constructor() : BaseNetworkPresenter<TierlistResultsView>() {

    lateinit var data: TierlistResultsNavigationData

    override fun initData() = viewState.showResults(data.results)

    fun onOpenSite() = onOpenWeb(data.url)
}
