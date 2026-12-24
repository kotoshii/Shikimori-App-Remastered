package com.gnoemes.shikimori.presentation.view.home

import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.home.domain.HomeSettings
import com.gnoemes.shikimori.presentation.presenter.home.HomePresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.base.fragment.TabRootFragment
import com.gnoemes.shikimori.presentation.view.home.adapter.HomeAdapter
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.hideRefresh
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.showRefresh
import com.gnoemes.shikimori.utils.widgets.VerticalSpaceItemDecorator
import javax.inject.Inject

class HomeFragment : BaseFragment<HomePresenter, HomeView>(), HomeView, TabRootFragment, HomeSettingsDialog.Callback {

    @Inject
    lateinit var imageLoader: ImageLoader

    @InjectPresenter
    lateinit var homePresenter: HomePresenter

    @ProvidePresenter
    fun providePresenter(): HomePresenter {
        return presenterProvider.get().apply {
            localRouter = (parentFragment as RouterProvider).localRouter
        }
    }

    companion object {
        private const val SETTINGS_SHEET_TAG = "homeSettings"

        fun newInstance() = HomeFragment()
    }

    private val homeAdapter by lazy {
        HomeAdapter(imageLoader, getPresenter()::onContentClicked, getPresenter()::onShortcutClicked, getPresenter()::onTileClicked,
                getPresenter()::onBlockOpened, getPresenter()::onRetryBlock, getPresenter()::onSiteFormClicked)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        screenToolbar?.apply {
            setTitle(R.string.common_main)
            inflateMenu(R.menu.menu_home)
            setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.item_refresh -> getPresenter().onRefresh()
                    R.id.item_home_settings -> getPresenter().onSettingsClicked()
                }
                true
            }
        }

        with(defaultList.refreshLayout) {
            setBackgroundColor(view.context.colorAttr(R.attr.colorSurface))
            setOnRefreshListener { getPresenter().onRefresh() }
        }
        with(defaultList.recyclerView) {
            adapter = homeAdapter
            layoutManager = LinearLayoutManager(context)
            //a block's cards take the place of its skeleton at once
            itemAnimator = null
            //the blocks stand 16 dp apart: the gap is above each block's title, its other rows bring their own
            addItemDecoration(VerticalSpaceItemDecorator(dp(16), true, firstCustomSpacing = dp(4),
                    ownSpacing = { !homeAdapter.isBlockHeader(it) }))
            //a block's cards stand 8 dp apart, the first one right under the block's title
            addItemDecoration(VerticalSpaceItemDecorator(dp(8), true, firstCustomSpacing = 0, lastCustomSpacing = 0,
                    ownSpacing = { !homeAdapter.isCardUnderCard(it) }))
            clipToPadding = false
            setPadding(0, 0, 0, dp(24))
            //the toolbar stays, as on the topic lists: it has the page's colour, so sliding away it looked like a line of the page
            isNestedScrollingEnabled = false
        }
    }

    //the adapter outlives this view: let go of the list, or the adapter keeps the old view tree
    override fun onDestroyView() {
        defaultList.recyclerView.adapter = null
        super.onDestroyView()
    }

    override fun onTabRootAction() {
        if (view == null) return
        defaultList.recyclerView.smoothScrollToPosition(0)
    }

    override fun onHomeSettingsChanged(settings: HomeSettings) = getPresenter().onSettingsChanged(settings)

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): HomePresenter = homePresenter

    override fun getFragmentLayout(): Int = R.layout.fragment_home

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showPage(rows: List<Any>) {
        homeAdapter.bindItems(rows)
        //a row's gap depends on the row above it, and the list keeps a row's gap until the row is bound again
        defaultList.recyclerView.invalidateItemDecorations()
    }

    override fun showUpdateTime(time: String?) {
        screenToolbar?.subtitle = time?.let { getString(R.string.home_updated, it) }
    }

    override fun showSettingsSheet(settings: HomeSettings) {
        if (childFragmentManager.findFragmentByTag(SETTINGS_SHEET_TAG) != null) return
        HomeSettingsDialog.newInstance(settings).show(childFragmentManager, SETTINGS_SHEET_TAG)
    }

    override fun showRefreshFailed() = showErrorMessage(getString(R.string.home_refresh_failed))

    override fun showIgnoredTopicsFailed() = showErrorMessage(getString(R.string.topic_ignored_failed))

    override fun onShowLoading() = defaultList.refreshLayout.showRefresh()

    override fun onHideLoading() = defaultList.refreshLayout.hideRefresh()
}
