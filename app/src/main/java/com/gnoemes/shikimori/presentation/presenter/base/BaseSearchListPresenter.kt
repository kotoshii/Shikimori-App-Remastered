package com.gnoemes.shikimori.presentation.presenter.base

import com.gnoemes.shikimori.presentation.presenter.common.TypedSearch
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseSearchListView
import com.gnoemes.shikimori.utils.appendHostIfNeed
import com.gnoemes.shikimori.utils.toUri

/** A list with a search over it (`BaseSearchListFragment`): another text is another list, from its first page. */
abstract class BaseSearchListPresenter<Items : Any, View : BaseSearchListView> : SitePaginationPresenter<Items, View>() {

    protected val typedSearch = TypedSearch(loadSlot(), { viewState.showQuery(it) }, ::loadAnotherList)

    override fun initData() {
        typedSearch.reset()
        super.initData()
    }

    //not the whole start: it would drop the search
    override fun onRetry() = loadData()

    /** For another search, sort or filter: from the top. */
    protected fun loadAnotherList() {
        viewState.showSearchBar()
        loadAnew()
    }

    fun onQuerySearch(query: String?) = typedSearch.onSubmitted(query)

    fun onQueryTextChanged(text: String) = typedSearch.onTextChanged(text)

    abstract fun onOpenSite()

    /** The same list on the site: its [page] takes the same [query]. */
    protected fun openSite(page: String, query: Map<String, String>) {
        val address = page.appendHostIfNeed().toUri().buildUpon()
        query.forEach { (name, value) -> address.appendQueryParameter(name, value) }
        onOpenWeb(address.toString())
    }
}
