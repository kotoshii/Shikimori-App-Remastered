package com.gnoemes.shikimori.presentation.presenter.review

import android.util.Log
import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.topic.WrittenTopics
import com.gnoemes.shikimori.domain.review.ReviewInteractor
import com.gnoemes.shikimori.domain.topic.TopicInteractor
import com.gnoemes.shikimori.domain.user.UserInteractor
import com.gnoemes.shikimori.entity.app.domain.exceptions.CensoredPageException
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.Screens
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.common.domain.isDeleted
import com.gnoemes.shikimori.entity.common.presentation.ClosedPageReason
import com.gnoemes.shikimori.entity.common.presentation.SkeletonItem
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.review.domain.ReviewDeletes
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.entity.review.domain.TitleReviewsNavigationData
import com.gnoemes.shikimori.entity.review.presentation.ReviewCardViewModel
import com.gnoemes.shikimori.entity.review.presentation.ReviewSkeleton
import com.gnoemes.shikimori.entity.topic.domain.TopicListType
import com.gnoemes.shikimori.entity.topic.domain.TopicNavigationData
import com.gnoemes.shikimori.entity.topic.presentation.DeleteQuestion
import com.gnoemes.shikimori.entity.topic.presentation.DeleteTarget
import com.gnoemes.shikimori.presentation.presenter.base.SitePaginationPresenter
import com.gnoemes.shikimori.presentation.presenter.common.paginator.PagesAfterDelete
import com.gnoemes.shikimori.presentation.presenter.common.whyClosed
import com.gnoemes.shikimori.presentation.presenter.review.converter.ReviewCardViewModelConverter
import com.gnoemes.shikimori.presentation.presenter.topic.provider.TopicResourceProvider
import com.gnoemes.shikimori.presentation.view.review.TitleReviewsTabView
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import javax.inject.Inject

/**
 * A tab of a title's reviews: all of them, or those of one [opinion]. It loads when the user first opens it ([onShown]); until then it
 * has grey cards that stand still. The site's own list is the only source (`SiteApi.getTitleReviews`).
 *
 * A review that the user deletes, here, in another tab or on its own page, fades in every tab and goes with the server's answer.
 */
@InjectViewState
class TitleReviewsTabPresenter @Inject constructor(
        private val interactor: ReviewInteractor,
        private val topicInteractor: TopicInteractor,
        private val userInteractor: UserInteractor,
        private val converter: ReviewCardViewModelConverter,
        private val topicResourceProvider: TopicResourceProvider,
        private val writtenTopics: WrittenTopics
) : SitePaginationPresenter<ReviewCardViewModel, TitleReviewsTabView>() {

    lateinit var data: TitleReviewsNavigationData

    /** Null for all the reviews. */
    var opinion: ReviewOpinion? = null

    private var isShown = false

    //the user the list was loaded for, null for a guest
    private var loadedFor: Long? = null

    //what the first page said of the title
    private var isCensored = false

    //the site has closed the list to the user
    private var isClosed = false

    private val closedLoad = loadSlot()

    //what has come, with the reviews that were deleted since
    private var loaded: List<ReviewCardViewModel> = emptyList()
    private var deletes = ReviewDeletes()
    private val pages = PagesAfterDelete(::loadReviews)

    override val firstLoadRows: List<SkeletonItem> = skeletons(isLoading = true)

    override fun onFirstViewAttach() {
        super.onFirstViewAttach()
        writtenTopics.reviewDeletes()
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(this::onDeletesChanged)
                .addToDisposables()
    }

    override fun initData() = waitToBeShown()

    private fun waitToBeShown() {
        isShown = false
        closedLoad.cancel()
        destroyPaginator()
        loaded = emptyList()
        viewState.onHideLoading()
        showEmptyError(false, null)
        viewState.showData(skeletons(isLoading = false))
        viewState.showContent(true)
    }

    /** The user looks at this tab. */
    fun onShown() {
        if (isShown) return
        isShown = true
        loadData()
    }

    //the user has signed in or out meanwhile, or is back from the site, where a closed list can be opened. The tab on screen loads
    //right after this ([onShown]), the others when they are opened
    override fun onViewReattached() {
        if (isShown && (isClosed || loadedFor != userInteractor.getSignedInUserId())) waitToBeShown()
    }

    override fun onRetry() = loadData()

    override fun loadData() {
        loadedFor = userInteractor.getSignedInUserId()
        isClosed = false
        closedLoad.cancel()
        super.loadData()
    }

    override fun loadPage(page: Int): Single<Page<ReviewCardViewModel>> {
        val ids = loaded.map { it.review.id }
        return pages.load(page, gone = deletes.gone.intersect(ids), running = deletes.running.intersect(ids))
    }

    //the texts' HTML is read off the main thread
    private fun loadReviews(page: Int): Single<Page<ReviewCardViewModel>> {
        val userId = loadedFor
        return interactor.getTitleReviews(data.url, opinion, page, isCensored)
                .observeOn(Schedulers.computation())
                .map { it.isCensored to it.page.map { reviews -> converter.convert(reviews, data.type, userId) } }
                .observeOn(AndroidSchedulers.mainThread())
                .doOnSuccess { (isCensored, _) ->
                    this.isCensored = isCensored
                    if (topicInteractor.takeIgnoredFailure()) viewState.showFailure(R.string.topic_ignored_failed)
                }
                .map { (_, cards) -> cards }
    }

    //a review written meanwhile moves the others down, and the next page begins with those that are here
    override fun rowsOf(data: List<ReviewCardViewModel>): List<Any> = data
            .distinctBy { it.review.id }
            .filterNot { it.review.id in deletes.gone }
            .map { if (it.review.id in deletes.running) it.copy(isBeingDeleted = true) else it }

    override fun showData(show: Boolean, data: List<ReviewCardViewModel>) {
        //a copy: the paginator goes on filling its own
        loaded = data.toList()
        if (show && rowsOf(loaded).isEmpty()) showNoRows() else super.showData(show, data)
    }

    private fun onDeletesChanged(deletes: ReviewDeletes) {
        this.deletes = deletes
        //a closed list has its reason in its place
        if (loaded.isEmpty() || isClosed) return
        val rows = rowsOf(loaded)
        if (rows.isEmpty()) showNoRows() else viewState.showData(rows)
    }

    override fun showEmptyError(show: Boolean, throwable: Throwable?) {
        when {
            !show || throwable == null || errorMessage(throwable) != null -> super.showEmptyError(show, throwable)
            throwable is CensoredPageException -> processErrors(throwable)
            else -> {
                Log.e(TAG, "the reviews of ${data.url} were not read", throwable)
                viewState.showContent(false)
                viewState.showUnread()
            }
        }
    }

    //a refresh that brought a page that cannot be read
    override fun showError(throwable: Throwable) {
        if (throwable !is CensoredPageException && errorMessage(throwable) == null) {
            Log.e(TAG, "the reviews of ${data.url} were not read", throwable)
            viewState.showFailure(R.string.reviews_unread)
        } else super.showError(throwable)
    }

    //the login on the site can end while the list is open
    override fun takesScreen(throwable: Throwable): Boolean = throwable is CensoredPageException || super.takesScreen(throwable)

    override fun processErrors(throwable: Throwable) {
        if (throwable is CensoredPageException) onListClosed() else super.processErrors(throwable)
    }

    //what is on screen stays until it is known why
    private fun onListClosed() {
        isClosed = true
        closedLoad.start {
            userInteractor.whyClosed().subscribe({
                viewState.showContent(false)
                viewState.showClosed(it)
            }, { showEmptyError(true, it) })
        }
    }

    fun onReviewClicked(review: ReviewCardViewModel) = router.navigateTo(Screens.TOPIC_DETAILS, TopicNavigationData(
            review.topicId,
            forumName = topicResourceProvider.getListName(TopicListType.Forum(ForumType.REVIEWS)),
            review = review.review
    ))

    fun onDeleteClicked(review: ReviewCardViewModel) = viewState.showDeleteDialog(DeleteQuestion(DeleteTarget.REVIEW, review.review.id))

    fun onDeleteCancelled() = viewState.showDeleteDialog(null)

    fun onDeleteConfirmed(question: DeleteQuestion) {
        onDeleteCancelled()
        //not dropped with the page: the user can leave right after this, and the review still has to go
        topicInteractor.deleteReview(question.id).subscribe({ onDeleteAnswer(question, it) }, { onDeleteAnswer(question, WriteResult.Failed(it)) })
    }

    //the card has gone, or is whole again, by itself (onDeletesChanged)
    private fun onDeleteAnswer(question: DeleteQuestion, result: WriteResult<Unit>) {
        if (result.isDeleted) viewState.showErrorMessage(topicResourceProvider.getDeleted(question.target))
        else {
            Log.e(TAG, "the review ${question.id} was not deleted: $result")
            viewState.showErrorMessage(topicResourceProvider.getNotDeleted(question.target))
        }
    }

    fun onClosedAction(reason: ClosedPageReason) = openForClosedPage(reason, userInteractor)

    fun onOpenSite() = onOpenWeb(data.siteUrl(opinion))

    private fun skeletons(isLoading: Boolean) = List(FIRST_LOAD_CARDS) { ReviewSkeleton(it, isLoading) }

    private companion object {
        const val TAG = "TitleReviews"
        const val FIRST_LOAD_CARDS = 3
    }
}
