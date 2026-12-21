package com.gnoemes.shikimori.presentation.view.tierlist

import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.app.domain.AppExtras
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistNavigationData
import com.gnoemes.shikimori.presentation.presenter.tierlist.TierlistPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.tierlist.adapter.TierlistAdapter
import com.gnoemes.shikimori.presentation.view.tierlist.adapter.TierlistBoardDecoration
import com.gnoemes.shikimori.presentation.view.tierlist.adapter.TierlistLines
import com.gnoemes.shikimori.utils.addBackButton
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.hideRefresh
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.showMenuIcons
import com.gnoemes.shikimori.utils.showRefresh
import com.gnoemes.shikimori.utils.widgets.VerticalSpaceItemDecorator
import com.gnoemes.shikimori.utils.withArgs
import javax.inject.Inject

/** A tierlist with one user's board, as one list (TierlistAdapter, rows from TierlistPresenter). */
class TierlistFragment : BaseFragment<TierlistPresenter, TierlistView>(), TierlistView {

    @Inject
    lateinit var imageLoader: ImageLoader

    @InjectPresenter
    lateinit var tierlistPresenter: TierlistPresenter

    @ProvidePresenter
    fun providePresenter(): TierlistPresenter = presenterProvider.get().apply {
        localRouter = (parentFragment as RouterProvider).localRouter
        data = requireNotNull(arguments?.getParcelable<TierlistNavigationData>(AppExtras.ARGUMENT_TIERLIST))
    }

    companion object {
        fun newInstance(data: TierlistNavigationData) = TierlistFragment().withArgs { putParcelable(AppExtras.ARGUMENT_TIERLIST, data) }
    }

    //kept with the fragment, not its view: what the user opened in the description stays while the view is rebuilt
    private val tierlistAdapter by lazy {
        TierlistAdapter(imageLoader, getPresenter()::onContentClicked, getPresenter(), getPresenter()::onDiscussionClicked,
                getPresenter()::onRateClicked, getPresenter()::onFillClicked, getPresenter()::onBoardChosen,
                getPresenter()::onPoolClicked, getPresenter()::onBlockOpened, getPresenter()::onFillerClicked, getPresenter()::onRetryMissing)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        screenToolbar?.apply {
            addBackButton { getPresenter().onBackPressed() }
            setTitle(R.string.tierlist)
            inflateMenu(R.menu.menu_tierlist)
            showMenuIcons()
            setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.item_share -> getPresenter().onShare()
                    R.id.item_open_in_browser -> getPresenter().onOpenSite()
                    R.id.item_author_tierlists -> getPresenter().onAuthorListsClicked()
                }
                true
            }
        }

        with(defaultList.refreshLayout) {
            setBackgroundColor(view.context.colorAttr(R.attr.colorSurface))
            setOnRefreshListener { getPresenter().onRefresh() }
        }
        with(defaultList.recyclerView) {
            adapter = tierlistAdapter
            layoutManager = LinearLayoutManager(context)
            //the page takes the place of its skeleton at once
            itemAnimator = null
            addItemDecoration(TierlistBoardDecoration(context))
            //the author's line has 8 dp of its own over it; below, only the titles of the blocks need a gap
            addItemDecoration(VerticalSpaceItemDecorator(dp(8), true, firstCustomSpacing = dp(4),
                    ownSpacing = { it > 0 && !tierlistAdapter.isBlockHeader(it) }))
            clipToPadding = false
            setPadding(0, 0, 0, dp(24))
            //the toolbar stays, as on the topic page
            isNestedScrollingEnabled = false
        }
    }

    //the adapter outlives this view: let go of the list, or the adapter keeps the old view tree
    override fun onDestroyView() {
        defaultList.recyclerView.adapter = null
        super.onDestroyView()
    }

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): TierlistPresenter = tierlistPresenter

    override fun getFragmentLayout(): Int = R.layout.fragment_tierlist

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showRows(rows: List<Any>) {
        tierlistAdapter.bindItems(TierlistLines.of(resources.configuration.screenWidthDp).cut(rows))
        //a row's gap depends on its place, and the list keeps a row's gap until the row is bound again
        defaultList.recyclerView.invalidateItemDecorations()
    }

    override fun showAuthorLists(show: Boolean) {
        screenToolbar?.menu?.findItem(R.id.item_author_tierlists)?.isVisible = show
    }

    override fun showNetworkView() {
        screenErrorView?.showFailed()
        super<BaseFragment>.showNetworkView()
    }

    override fun showUnavailable(isCensored: Boolean, canSignIn: Boolean) {
        screenErrorView?.showUnavailable(
                if (isCensored) R.string.tierlist_censored else R.string.tierlist_unavailable,
                if (isCensored) R.string.tierlist_censored_description else R.string.tierlist_unavailable_description,
                onSignIn = if (canSignIn) getPresenter()::onSiteSignIn else null
        ) { getPresenter().onOpenSite() }
        super<BaseFragment>.showNetworkView()
    }

    override fun showRefreshFailed() = showErrorMessage(getString(R.string.tierlist_refresh_failed))

    override fun onShowLoading() = defaultList.refreshLayout.showRefresh()

    override fun onHideLoading() = defaultList.refreshLayout.hideRefresh()
}
