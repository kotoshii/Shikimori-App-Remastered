package com.gnoemes.shikimori.presentation.presenter.home

import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.common.domain.FilterItem
import com.gnoemes.shikimori.entity.common.domain.Screens
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.BlockHeaderRow
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.home.domain.HomeTile
import com.gnoemes.shikimori.entity.home.presentation.HomeTilesRow
import com.gnoemes.shikimori.entity.main.BottomScreens
import com.gnoemes.shikimori.entity.search.presentation.SearchNavigationData
import com.gnoemes.shikimori.entity.search.presentation.SearchPayload
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.view.home.HomeView
import com.gnoemes.shikimori.utils.appendHostIfNeed
import org.joda.time.DateTime
import javax.inject.Inject

/** «Главная»: a page of blocks, sent to the view whole, as one list of rows. */
@InjectViewState
class HomePresenter @Inject constructor(
        private val shortcutsProvider: CatalogShortcutsProvider
) : BaseNetworkPresenter<HomeView>() {

    override fun initData() = showPage()

    //the seasons and the years in «Каталог» are today's, and the app can stay open for days
    override fun onViewReattached() = showPage()

    private fun showPage() = viewState.showPage(listOf(
            BlockHeaderRow(R.string.home_catalog),
            shortcutsProvider.getRow(DateTime.now()),
            BlockHeaderRow(R.string.home_community),
            HomeTilesRow(HomeTile.values().toList())
    ))

    fun onShortcutClicked(type: Type, filter: FilterItem) =
            router.navigateTo(BottomScreens.SEARCH, SearchNavigationData(SearchPayload(filter = filter), type))

    //tools/check_forums.py reads the forums from here too
    fun onTileClicked(tile: HomeTile) = when (tile) {
        HomeTile.FORUM -> router.navigateTo(Screens.FORUM)
        HomeTile.COLLECTIONS -> openTopics(ForumType.COLLECTIONS)
        HomeTile.CRITIQUES -> openTopics(ForumType.CRITIQUES)
        HomeTile.ARTICLES -> openTopics(ForumType.ARTICLES)
        HomeTile.RECOMMENDATIONS, HomeTile.TOP_ANIME -> onOpenWeb(tile.sitePath?.appendHostIfNeed())
    }

    private fun openTopics(type: ForumType) = router.navigateTo(Screens.TOPICS, type)
}
