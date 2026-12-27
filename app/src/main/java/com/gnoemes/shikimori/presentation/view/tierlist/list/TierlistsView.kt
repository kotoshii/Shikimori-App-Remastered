package com.gnoemes.shikimori.presentation.view.tierlist.list

import com.arellomobile.mvp.viewstate.strategy.AddToEndSingleStrategy
import com.arellomobile.mvp.viewstate.strategy.SkipStrategy
import com.arellomobile.mvp.viewstate.strategy.StateStrategyType
import com.gnoemes.shikimori.entity.common.domain.FilterItem
import com.gnoemes.shikimori.entity.search.presentation.FilterCategory
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseSearchListView

interface TierlistsView : BaseSearchListView {

    @StateStrategyType(SkipStrategy::class)
    fun showFilter(filters: HashMap<String, MutableList<FilterItem>>, categories: List<FilterCategory>?, sorts: List<FilterItem>?, searching: Boolean)

    @StateStrategyType(AddToEndSingleStrategy::class)
    fun updateFilterIcon(empty: Boolean)

    /** The strip that says that the site no longer knows the user's login. */
    @StateStrategyType(AddToEndSingleStrategy::class)
    fun showSiteLogin(show: Boolean)
}
