package com.gnoemes.shikimori.presentation.view.review

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Lifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.app.domain.AppExtras
import com.gnoemes.shikimori.entity.common.presentation.ClosedPageReason
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.entity.review.domain.TitleReviewsNavigationData
import com.gnoemes.shikimori.entity.review.presentation.ReviewCardViewModel
import com.gnoemes.shikimori.entity.topic.presentation.DeleteQuestion
import com.gnoemes.shikimori.presentation.presenter.review.TitleReviewsTabPresenter
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.presentation.view.base.fragment.BasePaginationFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.common.adapter.nameRes
import com.gnoemes.shikimori.presentation.view.review.adapter.ReviewsAdapter
import com.gnoemes.shikimori.presentation.view.topic.deleteDialog
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.widgets.VerticalSpaceItemDecorator
import com.gnoemes.shikimori.utils.withArgs
import javax.inject.Inject

/** One tab of [TitleReviewsFragment]. */
class TitleReviewsTabFragment : BasePaginationFragment<ReviewCardViewModel, TitleReviewsTabPresenter, TitleReviewsTabView>(), TitleReviewsTabView {

    @Inject
    lateinit var imageLoader: ImageLoader

    @InjectPresenter
    lateinit var tabPresenter: TitleReviewsTabPresenter

    @ProvidePresenter
    fun providePresenter(): TitleReviewsTabPresenter = presenterProvider.get().apply {
        localRouter = (parentFragment as RouterProvider).localRouter
        data = requireNotNull(requireArguments().getParcelable(AppExtras.ARGUMENT_TITLE_REVIEWS))
        opinion = tabOpinion
    }

    private val tabOpinion: ReviewOpinion?
        get() = requireArguments().getSerializable(AppExtras.ARGUMENT_REVIEW_OPINION) as? ReviewOpinion

    companion object {
        fun newInstance(data: TitleReviewsNavigationData, opinion: ReviewOpinion?) = TitleReviewsTabFragment().withArgs {
            putParcelable(AppExtras.ARGUMENT_TITLE_REVIEWS, data)
            putSerializable(AppExtras.ARGUMENT_REVIEW_OPINION, opinion)
        }
    }

    private val reviewsAdapter by lazy {
        ReviewsAdapter(
                imageLoader,
                getPresenter()::onNewReviewClicked,
                getPresenter()::onReviewClicked,
                getPresenter()::onEditClicked,
                getPresenter()::onDeleteClicked,
                getPresenter()::onContentClicked
        )
    }

    override val adapter: BasePaginationAdapter
        get() = reviewsAdapter

    //its own layout: the toolbar of fragment_base is the page's
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? =
            inflater.inflate(getFragmentLayout(), container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        defaultList.refreshLayout.setBackgroundColor(view.context.colorAttr(R.attr.colorSurface))
        with(defaultList.recyclerView) {
            adapter = this@TitleReviewsTabFragment.adapter
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(VerticalSpaceItemDecorator(dp(12), true, firstCustomSpacing = dp(16), lastCustomSpacing = dp(16),
                    ownSpacing = reviewsAdapter::hasOwnSpacing, spaceAfterOwn = dp(4)))
            addOnScrollListener(nextPageListener)
            isNestedScrollingEnabled = false
        }

        screenEmptyView?.setText(R.string.reviews_empty)
    }

    private var closeDeleteDialog: (() -> Unit)? = null

    //the adapter outlives this view: let go of the list, or the adapter keeps the old view tree
    override fun onDestroyView() {
        closeDeleteDialog?.invoke()
        closeDeleteDialog = null
        defaultList.recyclerView.adapter = null
        super.onDestroyView()
    }

    override fun onStart() {
        super.onStart()
        //asked of the page: the tab that the page has just left for another still has its old hint
        if ((parentFragment as TitleReviewsFragment).isOpen(tabOpinion)) getPresenter().onShown()
    }

    //the pager says which of its tabs is on screen, also before this one has started
    override fun setUserVisibleHint(isVisibleToUser: Boolean) {
        super.setUserVisibleHint(isVisibleToUser)
        if (isVisibleToUser && isStarted) getPresenter().onShown()
    }

    private val isStarted: Boolean
        get() = lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): TitleReviewsTabPresenter = tabPresenter

    override fun getFragmentLayout(): Int = R.layout.fragment_title_reviews_tab

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    //the button can come back over the cards, and the list would keep it out of sight above the first one. A new view has no rows yet: it
    //goes back to its place by itself
    override fun showData(data: List<Any>) {
        val list = defaultList.recyclerView
        val isAtTop = list.childCount > 0 && !list.canScrollVertically(-1)
        super.showData(data)
        if (isAtTop) list.scrollToPosition(0)
    }

    override fun showNetworkView() {
        screenErrorView?.showFailed()
        screenErrorView?.setText(R.string.common_error_message)
        super<BasePaginationFragment>.showNetworkView()
    }

    override fun showClosed(reason: ClosedPageReason) {
        screenErrorView?.showUnavailable(
                R.string.reviews_closed,
                when (reason) {
                    ClosedPageReason.GUEST -> R.string.reviews_closed_guest
                    ClosedPageReason.SITE_LOGIN -> R.string.review_site_login
                    ClosedPageReason.SITE_SETTINGS -> R.string.reviews_closed_settings
                },
                reason.action.nameRes,
                onAction = { getPresenter().onClosedAction(reason) }
        ) { getPresenter().onOpenSite() }
        super<BasePaginationFragment>.showNetworkView()
    }

    override fun showUnread() {
        screenErrorView?.showUnread(R.string.reviews_unread, R.string.reviews_on_site) { getPresenter().onOpenSite() }
        super<BasePaginationFragment>.showNetworkView()
    }

    //Android does not bring a plain dialog back with the screen: the kept command shows it again
    override fun showDeleteDialog(question: DeleteQuestion?) {
        closeDeleteDialog?.invoke()
        closeDeleteDialog = question?.let { context?.deleteDialog(it, getPresenter()::onDeleteConfirmed, getPresenter()::onDeleteCancelled) }
    }

    override fun showFailure(text: Int) = showErrorMessage(getString(text))
}
