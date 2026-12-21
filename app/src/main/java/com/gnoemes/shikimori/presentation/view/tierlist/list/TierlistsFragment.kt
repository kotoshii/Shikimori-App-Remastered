package com.gnoemes.shikimori.presentation.view.tierlist.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.FragmentTierlistsBinding
import com.gnoemes.shikimori.entity.common.domain.FilterItem
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.search.presentation.FilterCategory
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardViewModel
import com.gnoemes.shikimori.presentation.presenter.tierlist.TierlistsPresenter
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.presentation.view.base.fragment.BasePaginationFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.search.filter.FilterCallback
import com.gnoemes.shikimori.presentation.view.search.filter.FilterFragment
import com.gnoemes.shikimori.presentation.view.topic.list.adapter.TopicListAdapter
import com.gnoemes.shikimori.presentation.view.topic.list.adapter.TopicSiteFormAdapterDelegate
import com.gnoemes.shikimori.utils.addBackButton
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.placeUnderSearchBar
import com.gnoemes.shikimori.utils.setUpTypedSearch
import com.gnoemes.shikimori.utils.showMenuIcons
import com.gnoemes.shikimori.utils.showTypedText
import com.gnoemes.shikimori.utils.visibleIf
import com.gnoemes.shikimori.utils.widgets.VerticalSpaceItemDecorator
import javax.inject.Inject

/** The site's list of all tierlists: a toolbar that stays, and under it the catalog's screen with its floating search bar. */
class TierlistsFragment : BasePaginationFragment<TopicCardViewModel, TierlistsPresenter, TierlistsView>(), TierlistsView, FilterCallback {

    @Inject
    lateinit var imageLoader: ImageLoader

    @InjectPresenter
    lateinit var tierlistsPresenter: TierlistsPresenter

    @ProvidePresenter
    fun providePresenter(): TierlistsPresenter = presenterProvider.get().apply {
        localRouter = (parentFragment as RouterProvider).localRouter
    }

    companion object {
        fun newInstance() = TierlistsFragment()

        //the search bar's margin and its height: the list starts right below it, and its first row brings the gap
        private const val BAR_DP = 60
        private const val GAP_DP = 12
        //the filter button, 56 dp, and 16 dp under and over it
        private const val FAB_SPACE_DP = 88
    }

    private val topicAdapter by lazy {
        TopicListAdapter(imageLoader, getPresenter()::onContentClicked, getPresenter()::onSiteFormClicked, hasPictures = false,
                siteFormPlace = TopicSiteFormAdapterDelegate.Place.SEARCH, nicknameCallback = getPresenter()::onAuthorClicked)
    }

    override val adapter: BasePaginationAdapter
        get() = topicAdapter

    //its own layout, as «Поиск»: fragment_base has one more error view and empty view
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? =
            inflater.inflate(getFragmentLayout(), container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        screenToolbar?.apply {
            setTitle(R.string.forum_tierlists)
            addBackButton { getPresenter().onBackPressed() }
            inflateMenu(R.menu.menu_browser)
            showMenuIcons()
            setOnMenuItemClickListener {
                if (it.itemId == R.id.item_open_in_browser) getPresenter().onOpenSite()
                true
            }
        }

        binding.siteLoginView.bind(R.string.tierlists_site_login, getPresenter()::onOpenSite, getPresenter()::onSiteSignIn, getPresenter()::onSiteLoginClosed)

        with(binding.listView.toolbarCard) {
            toolbar.title = null
            toolbar.setNavigationIcon(R.drawable.ic_search)
            searchView.queryHint = getString(R.string.tierlist_search_hint)
            searchView.setUpTypedSearch(this@TierlistsFragment, getPresenter()::onQueryTextChanged, getPresenter()::onQuerySearch)
        }

        with(defaultList.recyclerView) {
            adapter = this@TierlistsFragment.adapter
            layoutManager = LinearLayoutManager(context)
            clipToPadding = false
            updatePadding(top = dp(BAR_DP), bottom = dp(FAB_SPACE_DP))
            addItemDecoration(VerticalSpaceItemDecorator(dp(8), true, firstCustomSpacing = dp(GAP_DP), lastCustomSpacing = 0,
                    ownSpacing = topicAdapter::hasOwnSpacing))
            addOnScrollListener(nextPageListener)
        }
        defaultList.refreshLayout.placeUnderSearchBar()

        binding.listView.fab.setOnClickListener { getPresenter().onFilterClicked() }

        screenEmptyView?.setText(R.string.search_nothing)
    }

    override fun onFiltersSelected(tag: String?, appliedFilters: HashMap<String, MutableList<FilterItem>>) =
            getPresenter().onFilterSelected(appliedFilters)

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): TierlistsPresenter = tierlistsPresenter

    private val binding by viewBinding(FragmentTierlistsBinding::bind)

    override fun getFragmentLayout(): Int = R.layout.fragment_tierlists

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showQuery(query: String) = binding.listView.toolbarCard.searchView.showTypedText(query)

    override fun showSearchBar() = binding.listView.appBarLayout.setExpanded(true)

    override fun showFilter(filters: HashMap<String, MutableList<FilterItem>>, categories: List<FilterCategory>?, sorts: List<FilterItem>?, searching: Boolean) =
            FilterFragment.open(this, Type.TIERLIST, filters, categories, sorts, searching)

    override fun updateFilterIcon(empty: Boolean) {
        binding.listView.fab.setImageResource(if (empty) R.drawable.ic_filter else R.drawable.ic_filter_edit)
    }

    override fun showSiteLogin(show: Boolean) = binding.siteLoginView.visibleIf { show }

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
