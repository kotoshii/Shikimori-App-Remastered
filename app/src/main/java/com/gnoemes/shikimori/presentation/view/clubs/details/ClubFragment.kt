package com.gnoemes.shikimori.presentation.view.clubs.details

import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.LayoutToolbarClubBinding
import com.gnoemes.shikimori.entity.app.domain.AppExtras
import com.gnoemes.shikimori.entity.club.presentation.ClubHeadRow
import com.gnoemes.shikimori.presentation.presenter.clubs.ClubPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.clubs.details.adapter.ClubAdapter
import com.gnoemes.shikimori.presentation.view.topic.details.adapter.CommentFold
import com.gnoemes.shikimori.utils.addBackButton
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.hideRefresh
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.showMenuIcons
import com.gnoemes.shikimori.utils.showRefresh
import com.gnoemes.shikimori.utils.widgets.NoAutoScrollLayoutManager
import com.gnoemes.shikimori.utils.widgets.VerticalSpaceItemDecorator
import com.gnoemes.shikimori.utils.withArgs
import com.google.android.material.appbar.AppBarLayout
import javax.inject.Inject

/** A club, as one list (ClubAdapter, rows from ClubPresenter). */
class ClubFragment : BaseFragment<ClubPresenter, ClubView>(), ClubView {

    @Inject
    lateinit var imageLoader: ImageLoader

    @InjectPresenter
    lateinit var clubPresenter: ClubPresenter

    @ProvidePresenter
    fun providePresenter(): ClubPresenter = presenterProvider.get().apply {
        localRouter = (parentFragment as RouterProvider).localRouter
        id = requireArguments().getLong(AppExtras.ARGUMENT_CLUB_ID)
    }

    companion object {
        private const val TOOLBAR_FADE_MILLIS = 150L

        fun newInstance(id: Long) = ClubFragment().withArgs { putLong(AppExtras.ARGUMENT_CLUB_ID, id) }
    }

    //kept with the fragment, not its view: what the user opened in the description stays while the view is rebuilt
    private val clubAdapter by lazy {
        ClubAdapter(imageLoader, getPresenter()::onContentClicked, getPresenter(), getPresenter()::onDiscussionClicked, getPresenter()::onTileClicked,
                getPresenter()::onPictureClicked, getPresenter()::onOpenSite, getPresenter()::onPartClicked, getPresenter()::onRetryPart)
    }

    //the club in the toolbar: of the view, so it goes with it
    private var toolbarClub: LayoutToolbarClubBinding? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        screenToolbar?.apply {
            addBackButton { getPresenter().onBackPressed() }
            //«Клуб» is in the view of the club, which takes its place
            title = null
            inflateMenu(R.menu.menu_site_page)
            showMenuIcons()
            setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.item_share -> getPresenter().onShare()
                    R.id.item_open_in_browser -> getPresenter().onOpenSite()
                }
                true
            }
            toolbarClub = LayoutToolbarClubBinding.inflate(layoutInflater, this, true)
        }
        //never slides away, and the list keeps its nested scrolling: without it the pull takes the finger that selects words in
        //the description (as on the topic page)
        (screenToolbar?.layoutParams as? AppBarLayout.LayoutParams)?.scrollFlags = 0

        with(defaultList.refreshLayout) {
            setBackgroundColor(view.context.colorAttr(R.attr.colorSurface))
            setOnRefreshListener { getPresenter().onRefresh() }
        }

        clubAdapter.commentFold = CommentFold(resources.configuration.screenHeightDp)
        with(defaultList.recyclerView) {
            adapter = clubAdapter
            layoutManager = NoAutoScrollLayoutManager(context)
            //a part takes the place of its skeleton at once
            itemAnimator = null
            //the parts stand 8 dp apart: the gap is above each part's title, its other rows bring their own
            addItemDecoration(VerticalSpaceItemDecorator(dp(8), ownSpacing = { !clubAdapter.isBlockHeader(it) }))
            //a part's cards stand 8 dp apart, the first one right under the part's title
            addItemDecoration(VerticalSpaceItemDecorator(dp(8), true, firstCustomSpacing = 0, lastCustomSpacing = 0,
                    ownSpacing = { !clubAdapter.isCardUnderCard(it) }))
            clipToPadding = false
            setPadding(0, 0, 0, dp(24))
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                //with no distance it is not a scroll but a layout with other rows on the screen, as when the page comes back to its
                //place: a fade then would show «Клуб» for a moment first
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) =
                        showToolbarClub(isTopAway(recyclerView), isFading = dy != 0)
            })
        }
    }

    //the adapter outlives this view: let go of the list, or the adapter keeps the old view tree
    override fun onDestroyView() {
        defaultList.recyclerView.adapter = null
        toolbarClub = null
        super.onDestroyView()
    }

    /** Whether the club's logo and name are above the screen's edge. */
    private fun isTopAway(list: RecyclerView): Boolean {
        val manager = list.layoutManager as LinearLayoutManager
        val first = manager.findFirstVisibleItemPosition()
        if (first != 0) return first > 0
        val head = manager.findViewByPosition(0) ?: return false
        val top = head.findViewById<View>(R.id.clubTopView) ?: return false
        return head.top + top.bottom <= 0
    }

    /** The club in the place of «Клуб», or the other way round. */
    private fun showToolbarClub(show: Boolean, isFading: Boolean) {
        val toolbar = toolbarClub ?: return
        if (toolbar.root.isSelected == show) return
        toolbar.root.isSelected = show
        showInToolbar(toolbar.toolbarClubView, show, isFading)
        showInToolbar(toolbar.toolbarTitleView, !show, isFading)
    }

    //both keep their place in the toolbar: it is also called while the list is laid out, when a view that comes back is not measured
    private fun showInToolbar(view: View, show: Boolean, isFading: Boolean) {
        val alpha = if (show) 1f else 0f
        //its end action does not run then
        view.animate().cancel()
        if (isFading) {
            view.visibility = View.VISIBLE
            view.animate()
                    .alpha(alpha)
                    .setDuration(TOOLBAR_FADE_MILLIS)
                    .withEndAction { if (!show) view.visibility = View.INVISIBLE }
        } else {
            view.alpha = alpha
            view.visibility = if (show) View.VISIBLE else View.INVISIBLE
        }
    }

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): ClubPresenter = clubPresenter

    override fun getFragmentLayout(): Int = R.layout.fragment_club

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showRows(rows: List<Any>) {
        val list = defaultList.recyclerView
        val isAtTop = list.childCount > 0 && !list.canScrollVertically(-1)
        clubAdapter.bindItems(rows)
        //a row's gap depends on the row above it, and the list keeps a row's gap until the row is bound again
        list.invalidateItemDecorations()
        //a list keeps the rows on screen in place: when the topics come before the club, its top would come in above them, out of
        //sight. A list with no rows laid out yet is one that Android will scroll back to its place
        if (isAtTop) list.scrollToPosition(0)

        val club = (rows.firstOrNull() as? ClubHeadRow)?.club
        toolbarClub?.apply {
            club?.let { toolbarLogoView.bind(imageLoader, it.logoUrl, it.isLogoHidden) }
            toolbarNameView.text = club?.name
        }
    }

    override fun showNetworkView() {
        showToolbarClub(false, isFading = false)
        screenErrorView?.showFailed()
        super<BaseFragment>.showNetworkView()
    }

    override fun showUnavailable(isGuest: Boolean) {
        showToolbarClub(false, isFading = false)
        screenErrorView?.showUnavailable(
                R.string.club_unavailable,
                if (isGuest) R.string.club_unavailable_guest else R.string.club_unavailable_description,
                onAction = if (isGuest) getPresenter()::onSignIn else null
        ) { getPresenter().onOpenSite() }
        super<BaseFragment>.showNetworkView()
    }

    override fun showRefreshFailed() = showErrorMessage(getString(R.string.club_refresh_failed))

    override fun showIgnoredTopicsFailed() = showErrorMessage(getString(R.string.topic_ignored_failed))

    override fun onShowLoading() = defaultList.refreshLayout.showRefresh()

    override fun onHideLoading() = defaultList.refreshLayout.hideRefresh()
}
