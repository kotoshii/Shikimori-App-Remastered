package com.gnoemes.shikimori.presentation.view.contest.details

import android.os.Bundle
import android.view.View
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.FragmentContestBinding
import com.gnoemes.shikimori.entity.app.domain.AppExtras
import com.gnoemes.shikimori.entity.contest.domain.ContestNavigationData
import com.gnoemes.shikimori.entity.contest.presentation.ContestTab
import com.gnoemes.shikimori.entity.contest.presentation.ContestTabsRow
import com.gnoemes.shikimori.presentation.presenter.contest.ContestPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.common.widget.ScrollShadowAppBar
import com.gnoemes.shikimori.presentation.view.contest.details.adapter.ContestAdapter
import com.gnoemes.shikimori.presentation.view.contest.details.adapter.ContestPinnedTabs
import com.gnoemes.shikimori.utils.addBackButton
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.hideRefresh
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.showMenuIcons
import com.gnoemes.shikimori.utils.showRefresh
import com.gnoemes.shikimori.utils.widgets.CenteredEndLayoutManager
import com.gnoemes.shikimori.utils.withArgs
import com.google.android.material.appbar.AppBarLayout
import javax.inject.Inject

/** A contest, as one list (ContestAdapter, rows from ContestPresenter). */
class ContestFragment : BaseFragment<ContestPresenter, ContestView>(), ContestView {

    @Inject
    lateinit var imageLoader: ImageLoader

    @InjectPresenter
    lateinit var contestPresenter: ContestPresenter

    @ProvidePresenter
    fun providePresenter(): ContestPresenter = presenterProvider.get().apply {
        localRouter = (parentFragment as RouterProvider).localRouter
        data = requireNotNull(arguments?.getParcelable<ContestNavigationData>(AppExtras.ARGUMENT_CONTEST))
    }

    companion object {
        fun newInstance(data: ContestNavigationData) = ContestFragment().withArgs { putParcelable(AppExtras.ARGUMENT_CONTEST, data) }
    }

    //kept with the fragment, not its view: what the user opened in the description stays while the view is rebuilt
    private val contestAdapter by lazy {
        ContestAdapter(imageLoader, getPresenter()::onContentClicked, getPresenter(), getPresenter()::onDiscussionClicked,
                getPresenter()::onSitePageClicked, ::onTabChosen, getPresenter()::onPartChosen, getPresenter()::onVoteClicked)
    }

    private val binding by viewBinding(FragmentContestBinding::bind)

    //of the view, so it goes with it
    private var pinnedTabs: ContestPinnedTabs? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        screenToolbar?.apply {
            addBackButton { getPresenter().onBackPressed() }
            setTitle(R.string.contest)
            inflateMenu(R.menu.menu_site_page)
            showMenuIcons()
            setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.item_share -> getPresenter().onShare()
                    R.id.item_open_in_browser -> getPresenter().onOpenSite()
                }
                true
            }
        }
        //never slides away, and the list keeps its nested scrolling: without it the pull takes the finger that selects words in
        //the description (as on the topic page)
        (screenToolbar?.layoutParams as? AppBarLayout.LayoutParams)?.scrollFlags = 0

        with(defaultList.refreshLayout) {
            setBackgroundColor(view.context.colorAttr(R.attr.colorSurface))
            setOnRefreshListener { getPresenter().onRefresh() }
        }

        with(defaultList.recyclerView) {
            adapter = contestAdapter
            layoutManager = CenteredEndLayoutManager(context, R.id.contestEmptyView)
            //another round takes the place of the last one at once
            itemAnimator = null
            clipToPadding = false
            setPadding(0, 0, 0, dp(16))
        }

        contestAdapter.setPinnedTabs(binding.pinnedTabsView)
        binding.pinnedTabsView.callback = ::onTabChosen
        pinnedTabs = ContestPinnedTabs(defaultList.recyclerView, contestAdapter, binding.pinnedTabsView, screenToolbar?.parent as? ScrollShadowAppBar)
    }

    //the adapter outlives this view: let go of the list, or the adapter keeps the old view tree
    override fun onDestroyView() {
        defaultList.recyclerView.adapter = null
        contestAdapter.setPinnedTabs(null)
        pinnedTabs = null
        super.onDestroyView()
    }

    //the matches of another round start under the chips, not from as far down as the last one was scrolled
    private fun onTabChosen(tab: ContestTab) {
        val wasPinned = pinnedTabs?.isShown == true
        getPresenter().onTabChosen(tab)
        if (wasPinned) pinnedTabs?.showStart()
    }

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): ContestPresenter = contestPresenter

    override fun getFragmentLayout(): Int = R.layout.fragment_contest

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showRows(rows: List<Any>) {
        contestAdapter.bindItems(rows)
        binding.pinnedTabsView.bind(rows.filterIsInstance<ContestTabsRow>().firstOrNull()?.tabs.orEmpty())
    }

    override fun showFailure(text: Int) = showErrorMessage(getString(text))

    override fun onShowLoading() = defaultList.refreshLayout.showRefresh()

    override fun onHideLoading() = defaultList.refreshLayout.hideRefresh()
}
