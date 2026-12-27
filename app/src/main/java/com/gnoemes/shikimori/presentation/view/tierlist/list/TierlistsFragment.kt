package com.gnoemes.shikimori.presentation.view.tierlist.list

import android.os.Bundle
import android.view.View
import androidx.core.view.updatePadding
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.common.domain.FilterItem
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.search.presentation.FilterCategory
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardViewModel
import com.gnoemes.shikimori.presentation.presenter.tierlist.TierlistsPresenter
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseSearchListFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.search.filter.FilterCallback
import com.gnoemes.shikimori.presentation.view.search.filter.FilterFragment
import com.gnoemes.shikimori.presentation.view.topic.list.adapter.TopicListAdapter
import com.gnoemes.shikimori.presentation.view.topic.list.adapter.TopicSiteFormAdapterDelegate
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.visible
import com.gnoemes.shikimori.utils.visibleIf
import com.gnoemes.shikimori.utils.widgets.VerticalSpaceItemDecorator
import javax.inject.Inject

/** The site's list of all tierlists. */
class TierlistsFragment : BaseSearchListFragment<TopicCardViewModel, TierlistsPresenter, TierlistsView>(), TierlistsView, FilterCallback {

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

    override val titleRes = R.string.forum_tierlists
    override val searchHintRes = R.string.tierlist_search_hint

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        searchListBinding.siteLoginView.bind(R.string.tierlists_site_login, getPresenter()::onOpenSite, getPresenter()::onSiteSignIn, getPresenter()::onSiteLoginClosed)

        with(defaultList.recyclerView) {
            updatePadding(bottom = dp(FAB_SPACE_DP))
            addItemDecoration(VerticalSpaceItemDecorator(dp(8), true, firstCustomSpacing = dp(GAP_DP), lastCustomSpacing = 0,
                    ownSpacing = topicAdapter::hasOwnSpacing))
        }

        with(searchListBinding.listView.fab) {
            visible()
            setOnClickListener { getPresenter().onFilterClicked() }
        }
    }

    override fun onFiltersSelected(tag: String?, appliedFilters: HashMap<String, MutableList<FilterItem>>) =
            getPresenter().onFilterSelected(appliedFilters)

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): TierlistsPresenter = tierlistsPresenter

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showFilter(filters: HashMap<String, MutableList<FilterItem>>, categories: List<FilterCategory>?, sorts: List<FilterItem>?, searching: Boolean) =
            FilterFragment.open(this, Type.TIERLIST, filters, categories, sorts, searching)

    override fun updateFilterIcon(empty: Boolean) {
        searchListBinding.listView.fab.setImageResource(if (empty) R.drawable.ic_filter else R.drawable.ic_filter_edit)
    }

    override fun showSiteLogin(show: Boolean) = searchListBinding.siteLoginView.visibleIf { show }
}
