package com.gnoemes.shikimori.presentation.view.base.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.FragmentSearchListBinding
import com.gnoemes.shikimori.presentation.presenter.base.BaseSearchListPresenter
import com.gnoemes.shikimori.utils.addBackButton
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.gone
import com.gnoemes.shikimori.utils.placeUnderSearchBar
import com.gnoemes.shikimori.utils.setUpTypedSearch
import com.gnoemes.shikimori.utils.showMenuIcons
import com.gnoemes.shikimori.utils.showTypedText
import com.gnoemes.shikimori.utils.visibleIf

/**
 * A list with a search over it, opened from the homepage: a toolbar that stays (←, the title, ⋮ «Открыть на сайте»), and under
 * it the catalog's screen with its floating search bar.
 */
abstract class BaseSearchListFragment<Items : Any, Presenter : BaseSearchListPresenter<Items, View>, View : BaseSearchListView>
    : BasePaginationFragment<Items, Presenter, View>(), BaseSearchListView {

    private companion object {
        //the search bar's margin and its height: the list starts right below it, and its first row brings the gap
        const val BAR_DP = 60
        const val BOTTOM_DP = 8
    }

    @get:StringRes
    protected abstract val titleRes: Int

    /** What to type, in the empty field. */
    @get:StringRes
    protected abstract val searchHintRes: Int

    protected val searchListBinding by viewBinding(FragmentSearchListBinding::bind)

    override fun getFragmentLayout(): Int = R.layout.fragment_search_list

    //its own layout, as «Поиск»: fragment_base has one more error view and empty view
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): android.view.View? =
            inflater.inflate(getFragmentLayout(), container, false)

    override fun onViewCreated(view: android.view.View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        screenToolbar?.apply {
            setTitle(titleRes)
            addBackButton { getPresenter().onBackPressed() }
            inflateMenu(R.menu.menu_browser)
            showMenuIcons()
            setOnMenuItemClickListener {
                if (it.itemId == R.id.item_open_in_browser) getPresenter().onOpenSite()
                true
            }
        }

        with(searchListBinding.listView.toolbarCard) {
            toolbar.title = null
            toolbar.setNavigationIcon(R.drawable.ic_search)
            searchView.queryHint = getString(searchHintRes)
            searchView.setUpTypedSearch(this@BaseSearchListFragment, getPresenter()::onQueryTextChanged, getPresenter()::onQuerySearch)
        }

        with(defaultList.recyclerView) {
            adapter = this@BaseSearchListFragment.adapter
            layoutManager = LinearLayoutManager(context)
            clipToPadding = false
            updatePadding(top = dp(BAR_DP), bottom = dp(BOTTOM_DP))
            addOnScrollListener(nextPageListener)
        }
        defaultList.refreshLayout.placeUnderSearchBar()

        //the catalog's; a list with filters shows it
        searchListBinding.listView.fab.gone()

        screenEmptyView?.setText(R.string.search_nothing)
    }

    override fun showQuery(query: String) = searchListBinding.listView.toolbarCard.searchView.showTypedText(query)

    override fun showSearchBar() = searchListBinding.listView.appBarLayout.setExpanded(true)

    //its text and buttons: the screen's own (`SiteLoginView.bind`)
    override fun showSiteLogin(show: Boolean) = searchListBinding.siteLoginView.visibleIf { show }

    //the empty and the error view do not scroll, so a bar that had slid away could not come back over them (P10-T3 Q23)
    override fun showEmptyView() {
        super<BasePaginationFragment>.showEmptyView()
        showSearchBar()
    }

    override fun showNetworkView() {
        super<BasePaginationFragment>.showNetworkView()
        showSearchBar()
    }
}
