package com.gnoemes.shikimori.presentation.presenter.topic.details

import android.util.Log
import androidx.annotation.StringRes
import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.topic.WrittenTopics
import com.gnoemes.shikimori.domain.anime.AnimeInteractor
import com.gnoemes.shikimori.domain.club.ClubInteractor
import com.gnoemes.shikimori.domain.comment.CommentInteractor
import com.gnoemes.shikimori.domain.manga.MangaInteractor
import com.gnoemes.shikimori.domain.report.ReportInteractor
import com.gnoemes.shikimori.domain.review.ReviewInteractor
import com.gnoemes.shikimori.domain.topic.TopicInteractor
import com.gnoemes.shikimori.domain.user.UserInteractor
import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.entity.app.domain.exceptions.CensoredPageException
import com.gnoemes.shikimori.entity.app.domain.exceptions.ServiceCodeException
import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.club.domain.ClubAccess
import com.gnoemes.shikimori.entity.club.domain.ClubCommentPolicy
import com.gnoemes.shikimori.entity.comment.domain.Comment
import com.gnoemes.shikimori.entity.comment.domain.CommentableType
import com.gnoemes.shikimori.entity.comment.presentation.CommentAction
import com.gnoemes.shikimori.entity.comment.presentation.CommentViewModel
import com.gnoemes.shikimori.entity.comment.presentation.input.CommentReply
import com.gnoemes.shikimori.entity.comment.presentation.input.InputAccess
import com.gnoemes.shikimori.entity.comment.presentation.input.InputTarget
import com.gnoemes.shikimori.entity.comment.presentation.input.QuoteSource
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.Screens
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.common.domain.isDeleted
import com.gnoemes.shikimori.entity.common.presentation.BlockErrorAction
import com.gnoemes.shikimori.entity.common.presentation.BlockErrorRow
import com.gnoemes.shikimori.entity.common.presentation.ClosedPageReason
import com.gnoemes.shikimori.entity.common.presentation.richtext.LinkTarget
import com.gnoemes.shikimori.entity.report.domain.ReportAnswer
import com.gnoemes.shikimori.entity.report.domain.ReportTarget
import com.gnoemes.shikimori.entity.report.presentation.ReportAction
import com.gnoemes.shikimori.entity.report.presentation.ReportQuestion
import com.gnoemes.shikimori.entity.review.domain.EditReviewNavigationData
import com.gnoemes.shikimori.entity.review.domain.OwnReview
import com.gnoemes.shikimori.entity.review.domain.ReviewCard
import com.gnoemes.shikimori.entity.review.domain.ReviewedTitle
import com.gnoemes.shikimori.entity.search.presentation.SearchItem
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistNavigationData
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicMarks
import com.gnoemes.shikimori.entity.topic.domain.TopicNavigationData
import com.gnoemes.shikimori.entity.topic.domain.TopicType
import com.gnoemes.shikimori.entity.topic.presentation.CommentSendingRow
import com.gnoemes.shikimori.entity.topic.presentation.CommentSkeletonRow
import com.gnoemes.shikimori.entity.topic.presentation.CommentsHeaderRow
import com.gnoemes.shikimori.entity.topic.presentation.CommentsMoreRow
import com.gnoemes.shikimori.entity.topic.presentation.DeleteQuestion
import com.gnoemes.shikimori.entity.topic.presentation.DeleteTarget
import com.gnoemes.shikimori.entity.topic.presentation.NoCommentsRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicBlock
import com.gnoemes.shikimori.entity.topic.presentation.TopicGroupsRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicLinkedRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicLinkedSkeletonRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicOwnRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicSkeletonRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicTagsRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicUserViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicVotesRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicVotesSkeletonRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicVotesViewModel
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.presenter.common.paginator.GaplessPages
import com.gnoemes.shikimori.presentation.presenter.common.paginator.PageOffsetPaginator
import com.gnoemes.shikimori.presentation.presenter.common.paginator.ViewController
import com.gnoemes.shikimori.presentation.presenter.common.whyClosed
import com.gnoemes.shikimori.presentation.presenter.topic.converter.CommentViewModelConverter
import com.gnoemes.shikimori.presentation.presenter.topic.converter.TopicViewModelConverter
import com.gnoemes.shikimori.presentation.presenter.topic.converter.canDeleteTopic
import com.gnoemes.shikimori.presentation.presenter.topic.converter.canEditTopic
import com.gnoemes.shikimori.presentation.presenter.topic.converter.pageClub
import com.gnoemes.shikimori.presentation.presenter.topic.converter.reviewedName
import com.gnoemes.shikimori.presentation.presenter.topic.converter.reviewedTitle
import com.gnoemes.shikimori.presentation.presenter.topic.converter.topicEditPage
import com.gnoemes.shikimori.presentation.presenter.topic.provider.TopicResourceProvider
import com.gnoemes.shikimori.presentation.view.topic.details.TopicView
import com.gnoemes.shikimori.utils.appendHostIfNeed
import io.reactivex.Maybe
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.functions.BiFunction
import io.reactivex.schedulers.Schedulers
import org.joda.time.DateTime
import javax.inject.Inject

/**
 * A topic: its post, then its comments, as one list whose rows this presenter builds ([showRows]). The comments
 * come a page at a time, newest first; «Загрузить ещё» adds the next older page under itself and every page
 * loaded stays, as on the site (P8-T4, the one-list step, Q30).
 *
 * Not a paged-list presenter (`BasePaginationPresenter`): that base puts a spinner at the end of its list and
 * loads pages as the list scrolls, which does not fit a post with «Загрузить ещё» above its comments. It uses
 * the same page loader, [PageOffsetPaginator].
 */
@InjectViewState
class TopicPresenter @Inject constructor(
        private val interactor: TopicInteractor,
        private val commentInteractor: CommentInteractor,
        private val converter: TopicViewModelConverter,
        private val resourceProvider: TopicResourceProvider,
        private val commentConverter: CommentViewModelConverter,
        private val userInteractor: UserInteractor,
        private val clubInteractor: ClubInteractor,
        private val reportInteractor: ReportInteractor,
        private val reviewInteractor: ReviewInteractor,
        private val animeInteractor: AnimeInteractor,
        private val mangaInteractor: MangaInteractor,
        private val writtenTopics: WrittenTopics
) : BaseNetworkPresenter<TopicView>(), ViewController<CommentViewModel> {

    lateinit var data: TopicNavigationData

    private val id: Long
        get() = data.id

    //the user the page was loaded for, null for a guest: what they may do with the comments comes with them
    private var loadedFor: Long? = null

    //the user's changes of the topic in its form when it was last asked for: another number since means one more
    private var loadedChanges = 0

    private lateinit var topic: Topic
    //the post, read: the page shows nothing until it is here, so the post owns the screen
    private var post: TopicViewModel? = null

    //what a review is about, which comes after the post
    private var reviewed: TopicLinkedRow? = null

    //a review's opinion and votes, which only the site has
    private var card: CardState = CardState.Loading

    //the user went to the site for it, to sign in or to change the settings there
    private var hasLeftForCard = false

    //of a collection or a tierlist, when they are known
    private var marks: TopicMarks? = null

    //what the club lets the user do in its topic; null on other topics, for a guest, and until it is known
    private var club: ClubAccess? = null

    //the input waits for it
    private var isClubAwaited = false

    //the tab of a collection's group
    private var chosenGroup = 0

    //every comment loaded, newest first as the api sends them; the page shows them oldest first
    private var comments: List<CommentViewModel> = emptyList()
    private var areCommentsLoading = false
    private var haveCommentsFailed = false
    private var areAllLoaded = false

    //comments the input posted here, oldest first: shown after the loaded ones until a load brings them too
    private var posted: List<CommentViewModel> = emptyList()

    //the user's comment that the input has sent, until its answer comes
    private var sending: CommentSendingRow? = null

    //what the user changed here since the comments were loaded: the paginator keeps its own copies of the pages, and gives
    //the old ones again with every next page
    private val edited = HashMap<Long, CommentViewModel>()
    private val gone = HashSet<Long>()

    //those the server has been asked to delete: they stay, faded, until it answers, so the list does not move for nothing
    private val deleting = HashSet<Long>()

    //whether the user ignores the topic; null for a guest, and until it is known
    private var isIgnored: Boolean? = null

    //the server has been asked to delete the topic itself
    private var isTopicBeingDeleted = false

    private val commentLoad = loadSlot()

    private var paginator: PageOffsetPaginator<CommentViewModel>? = null
    private val pages = GaplessPages(::loadComments) { it.id }

    //one topic load at a time, closed with the screen: it was never disposed (T5-17)
    private val topicLoad = loadSlot()
    private val refreshLoad = loadSlot()
    private val reviewedLoad = loadSlot()
    private val cardLoad = loadSlot()
    private val marksLoad = loadSlot()
    private val clubLoad = loadSlot()
    private val ignoredLoad = loadSlot()

    /** The whole page from its skeleton: also «Повторить» on the error view, and for another user. */
    override fun initData() {
        loadedFor = userInteractor.getSignedInUserId()
        refreshLoad.cancel()
        clubLoad.cancel()
        ignoredLoad.cancel()
        cardLoad.cancel()
        marksLoad.cancel()
        post = null
        reviewed = null
        card = data.review?.let { CardState.Loaded(it) } ?: CardState.Loading
        hasLeftForCard = false
        marks = data.marks
        club = null
        isClubAwaited = false
        comments = emptyList()
        posted = emptyList()
        sending = null
        edited.clear()
        gone.clear()
        deleting.clear()
        isIgnored = null
        isTopicBeingDeleted = false
        haveCommentsFailed = false
        areAllLoaded = false

        viewState.onHideLoading()
        viewState.hideNetworkView()
        viewState.showMenu(show = false, canReport = false, isIgnored = null)
        viewState.showContent(true)
        viewState.showRows(listOf(TopicSkeletonRow))
        loadTopic()
        paginator?.release()
        paginator = PageOffsetPaginator(pages::load, this).apply { refresh() }
    }

    //the user signed in or out on a screen in another tab, or has changed the topic in the form that was over this page
    override fun onViewReattached() {
        if (loadedFor != userInteractor.getSignedInUserId()) initData()
        else if (loadedChanges != writtenTopics.changes(id)) onChanged()
        else if (hasLeftForCard) reloadCard()
    }

    private fun onChanged() {
        //the opinion that a review had in the list it was opened from
        data = data.copy(review = null)
        onRefresh()
    }

    override fun onDestroy() {
        super.onDestroy()
        paginator?.release()
        paginator = null
    }

    /** The pull and ⟳: what is on screen stays until the topic and its newest comments have both come. */
    fun onRefresh() {
        //the app has signed the user out since the page was loaded
        if (loadedFor != userInteractor.getSignedInUserId()) {
            initData()
            return
        }
        if (post == null) {
            //the first load goes on
            viewState.onHideLoading()
            return
        }
        refreshLoad.start {
            viewState.onShowLoading()
            Single.zip(getTopic(), loadComments(FIRST_PAGE), BiFunction { topic, page -> topic to page })
                    .subscribe({ (topic, page) -> onRefreshed(topic, page) }, this::onRefreshFailed)
        }
    }

    //the comments are the server's now. What was posted here is not kept, also when it is not among them: it can be deleted on the
    //site (P15-T5 Q16)
    private fun onRefreshed(loaded: Pair<Topic, TopicViewModel>, firstPage: Page<CommentViewModel>) {
        posted = emptyList()
        edited.clear()

        viewState.onHideLoading()
        showTopic(loaded.first, loaded.second)
        pages.startFrom(firstPage)
        paginator?.restart(firstPage)
    }

    private fun onRefreshFailed(throwable: Throwable) {
        Log.e(TAG, "topic $id did not load again", throwable)
        viewState.onHideLoading()
        if (isNotFound(throwable)) {
            showGone()
            return
        }
        viewState.showRefreshFailed()
        showSignedOutMessage(throwable)
    }

    private fun loadTopic() = topicLoad.start {
        getTopic().subscribe({ (loaded, item) ->
            showTopic(loaded, item)
            showRows()
        }, this::onTopicFailed)
    }

    //reading a long post's HTML takes a while, so it runs off the main thread
    private fun getTopic(): Single<Pair<Topic, TopicViewModel>> {
        loadedChanges = writtenTopics.changes(id)
        return interactor.getDetails(id)
                .observeOn(Schedulers.computation())
                .map { it to converter.convertTopic(it, data.title) }
                .observeOn(AndroidSchedulers.mainThread())
    }

    //all but the rows
    private fun showTopic(loaded: Topic, item: TopicViewModel) {
        val isFirstLoad = post == null
        topic = loaded
        post = item
        viewState.setTitle(loaded.forumName)
        showMenu()
        loadIgnored()
        loadClub(loaded, isFirstLoad)
        showCommentInput()
        item.reviewed?.let { loadReviewed(it) }
        //known from the list that the review was opened from; a refresh asks for the votes as they are now
        if (loaded.type == TopicType.REVIEW && !(isFirstLoad && data.review != null)) loadCard()
        if (loaded.type == TopicType.COLLECTION && marks == null) loadMarks()
    }

    //as on the site, where the bots' topics have no reports
    private fun showMenu() =
            viewState.showMenu(show = true, canReport = userInteractor.isSignedIn() && topic.user.id !in SITE_BOTS, isIgnored = isIgnored)

    private fun loadIgnored() {
        if (!userInteractor.isSignedIn()) return
        ignoredLoad.start {
            interactor.isIgnored(id).subscribe({
                showIgnored(it)
                if (interactor.takeIgnoredFailure()) viewState.showErrorMessage(resourceProvider.ignoredTopicsFailed)
            }, { Log.e(TAG, "whether the topic $id is ignored: $it") })
        }
    }

    private fun showIgnored(isIgnored: Boolean) {
        this.isIgnored = isIgnored
        //else the page is loading anew
        if (post == null) return
        showMenu()
        showRows()
    }

    /** «Игнорировать», «Не игнорировать». Not dropped with the page, as a report. */
    fun onIgnoreClicked() {
        interactor.setIgnored(id, isIgnored != true).subscribe(this::onIgnoreAnswer) { onIgnoreAnswer(WriteResult.Failed(it)) }
    }

    private fun onIgnoreAnswer(result: WriteResult<Boolean>) {
        if (result is WriteResult.Done) {
            showIgnored(result.value)
            viewState.showErrorMessage(resourceProvider.getIgnored(result.value))
        } else {
            Log.e(TAG, "the topic $id was not ignored, or still is: $result")
            viewState.showErrorMessage(resourceProvider.reportFailed)
        }
    }

    //the topic says who may comment in the club (a club page's does not), but not whether the user is one of them. Only a first
    //load waits for that, and only in a club that does not let everybody comment, or may not; when it fails, the input is there,
    //and the server refuses whom it must
    private fun loadClub(topic: Topic, isFirstLoad: Boolean) {
        val id = when (topic.type) {
            TopicType.CLUB, TopicType.CLUB_USER -> topic.linkedId
            TopicType.CLUB_PAGE -> pageClub(topic.url)
            else -> null
        } ?: return
        if (!userInteractor.isSignedIn()) return
        isClubAwaited = isFirstLoad && (topic.linked as? Club)?.policyComment != ClubCommentPolicy.FREE
        clubLoad.start {
            clubInteractor.getAccess(id).subscribe({
                club = it
                onClubAnswered()
                //its admin may change and delete the topic
                if (it.isAdmin) showRows()
            }, {
                Log.e(TAG, "what the club $id lets the user do: $it")
                onClubAnswered()
            })
        }
    }

    private fun onClubAnswered() {
        isClubAwaited = false
        showCommentInput()
    }

    private fun onTopicFailed(throwable: Throwable) {
        Log.e(TAG, "topic $id did not load", throwable)
        if (isNotFound(throwable)) {
            showGone()
            return
        }
        viewState.showContent(false)
        //also for a topic that could not be read, which has no message
        viewState.showNetworkView()
        errorMessage(throwable)?.let(viewState::showErrorMessage)
    }

    /**
     * «Топик недоступен», also in the place of a page that was open: at once, with no other request (P15-T5 Q25, Q26). What is still
     * on its way does not come back to the page.
     */
    private fun showGone() {
        refreshLoad.cancel()
        clubLoad.cancel()
        ignoredLoad.cancel()
        reviewedLoad.cancel()
        cardLoad.cancel()
        marksLoad.cancel()
        paginator?.release()
        paginator = null
        post = null

        viewState.onHideLoading()
        viewState.showMenu(show = false, canReport = false, isIgnored = null)
        viewState.showContent(false)
        viewState.showUnavailable()
    }

    private fun isNotFound(throwable: Throwable): Boolean = (throwable as? ServiceCodeException)?.serviceCode == HTTP_NOT_FOUND

    //the page is whole without it: when it fails, its name from the review's own title is enough, or what a refresh found there
    private fun loadReviewed(title: LinkTarget.Screen) = reviewedLoad.start {
        val load =
                if (title.type == Type.ANIME) animeInteractor.getDetails(title.id).map { converter.convertReviewed(it) }
                else mangaInteractor.getDetails(title.id, title.type).map { converter.convertReviewed(it) }
        load.subscribe({ showReviewed(it) }, {
            Log.e(TAG, "what the review is about: $it")
            if (reviewed == null) showReviewed(converter.convertReviewedName(topic, title.type))
        })
    }

    private fun showReviewed(row: TopicLinkedRow) {
        reviewed = row
        showRows()
    }

    //what a refresh finds there stays until the new one comes
    private fun loadCard() {
        if (card !is CardState.Loaded) card = CardState.Loading
        cardLoad.start {
            val load = topic.linkedId?.let { reviewInteractor.getCard(it, topic.user.nickname, topic.dateCreated) } ?: Maybe.empty()
            load.subscribe({ showCard(CardState.Loaded(it)) }, this::onCardFailed, { showCard(CardState.Failed(R.string.review_failed, canRetry = false)) })
        }
    }

    private fun onCardFailed(throwable: Throwable) {
        Log.e(TAG, "the opinion and the votes of the review ${topic.linkedId}", throwable)
        when {
            //an 18+ profile closes its author's list; the title's list, which has the review too, can be open
            throwable is CensoredPageException && data.review == null -> onCardClosed()
            card is CardState.Loaded -> viewState.showErrorMessage(resourceProvider.reviewFailed)
            else -> {
                showCard(CardState.Failed(R.string.review_failed, canRetry = true))
                showErrorText(throwable)
            }
        }
    }

    private fun onCardClosed() = cardLoad.start { userInteractor.whyClosed().subscribe({ showCard(CardState.Closed(it)) }, this::onCardFailed) }

    private fun reloadCard() {
        hasLeftForCard = false
        loadCard()
        showRows()
    }

    private fun onCardAction() {
        when (val state = card) {
            is CardState.Closed -> {
                //the page loads anew for a guest who has signed in
                hasLeftForCard = userInteractor.isSignedIn()
                openForClosedPage(state.reason, userInteractor)
            }
            is CardState.Failed -> reloadCard()
            else -> Unit
        }
    }

    private fun showCard(state: CardState) {
        card = state
        showRows()
    }

    //a collection opened from a link, not from its card. A tierlist's topic opens from the tierlist, which knows them, and the api
    //has no other way to ask. When they do not load, the page is without them
    private fun loadMarks() {
        val collectionId = topic.linkedId ?: return
        marksLoad.start {
            interactor.getCollectionTopic(collectionId)
                    .observeOn(Schedulers.computation())
                    .flatMap { listed -> converter.marksOf(listed)?.let { Maybe.just(it) } ?: Maybe.empty() }
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe({
                        marks = it
                        showRows()
                    }, { Log.e(TAG, "the marks of the collection $collectionId: $it") })
        }
    }

    /**
     * «Открыть на сайте», «Оценить на сайте». A topic that did not load is known by its id alone: the site leads on from any
     * section to the topic's own, and has no address without one (2026-12-24).
     */
    fun onOpenSite() = onOpenWeb(if (::topic.isInitialized) topic.url else "/forum/site/$id".appendHostIfNeed())

    fun onShareClicked() = router.navigateTo(Screens.SHARE, topic.url)

    fun onCopyLinkClicked() = viewState.copyLink(R.string.topic, topic.url)

    /** «Заметка» on a poster of a collection. */
    fun onNoteClicked(item: SearchItem) {
        item.note?.let { viewState.showNote(item.name, it.html) }
    }

    fun onGroupClicked(index: Int) {
        if (index == chosenGroup) return
        chosenGroup = index
        showRows()
    }

    fun onTierlistClicked() {
        topic.linkedId?.let { router.navigateTo(Screens.TIERLIST, TierlistNavigationData(it, topic.user.id)) }
    }

    //the input shows itself only while the user is signed in (P15-T1 Q29 a)
    private fun showCommentInput() {
        viewState.showCommentInput(InputTarget.Comments(CommentableType.TOPIC, id), inputAccess)
    }

    private val inputAccess: InputAccess
        get() {
            val club = club ?: return if (isClubAwaited) InputAccess.LOADING else InputAccess.OPEN
            return when {
                club.canComment -> InputAccess.OPEN
                club.policyComment == ClubCommentPolicy.ADMINS -> InputAccess.ADMINS_ONLY
                else -> InputAccess.MEMBERS_ONLY
            }
        }

    /** The input has sent a new comment: it stands at the end, faded, until the answer comes. */
    fun onCommentSent() {
        sending = CommentSendingRow(userInteractor.getSignedInUser() ?: return)
        showRows()
        viewState.scrollToEnd()
    }

    /** Nothing came of it. */
    fun onCommentNotSent() {
        sending = null
        showRows()
    }

    /**
     * A comment the input posted: the newest, so last on the page, which shows the oldest first (P15-T1 Q24 a). Its
     * HTML is read off the main thread, as the loaded ones are.
     */
    fun onCommentPosted(comment: Comment) = convert(comment) {
        sending = null
        posted = posted + it
        showRows()
        viewState.scrollToEnd()
    }

    /** The user changed a comment: its row stays in its place, with the new text. */
    fun onCommentEdited(comment: Comment) = convert(comment) {
        edited[it.id] = it
        showRows()
    }

    /** The comment to be changed is not on the server any more. */
    fun onCommentGone(id: Long) {
        gone += id
        showRows()
        viewState.showErrorMessage(resourceProvider.getDeleted(DeleteTarget.COMMENT))
    }

    private fun convert(comment: Comment, onConverted: (CommentViewModel) -> Unit) {
        Single.fromCallable { commentConverter.convertComment(comment) }
                .subscribeOn(Schedulers.computation())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ onConverted(it) }, {
                    //one that was sent is on the server, and a refresh brings it
                    onCommentNotSent()
                    showErrorText(it)
                })
                .addToDisposables()
    }

    ///////////////////////////////////////////////////////////////////////////
    // THE «КОММЕНТАРИЙ» SHEET (S7 §3.6, §4.3, §6.4), and «Цитировать» for the words selected in a text. Only for a signed-in
    // user, checked at the tap: a page left open over a sign-out stays (P15-T1 Q29 a)
    ///////////////////////////////////////////////////////////////////////////

    fun hasActions(comment: CommentViewModel): Boolean = userInteractor.isSignedIn() && !comment.isBeingDeleted

    fun onCommentClicked(comment: CommentViewModel) {
        if (!hasActions(comment)) return
        viewState.showCommentActions(comment.id, CommentAction.values().filter { isOffered(it, comment) })
    }

    private fun isOffered(action: CommentAction, comment: CommentViewModel): Boolean = when (action) {
        CommentAction.REPLY, CommentAction.QUOTE -> canReply()
        CommentAction.EDIT -> comment.isEditable
        //an admin of the club may delete any comment in its topics
        CommentAction.DELETE -> comment.isEditable || club?.isAdmin == true
        CommentAction.OPEN_PROFILE, CommentAction.COPY_LINK, CommentAction.REPORT -> true
    }

    /** There is an input for a new comment. */
    fun canReply(): Boolean = userInteractor.isSignedIn() && inputAccess == InputAccess.OPEN

    fun onCommentAction(action: CommentAction, id: Long) {
        when (action) {
            CommentAction.REPLY -> withComment(id) { viewState.replyTo(CommentReply(it.id, it.userId, it.userData.user.nickname), it.isOfftopic) }
            CommentAction.QUOTE -> withComment(id) { onCommentQuoted(it, it.body.orEmpty()) }
            CommentAction.EDIT -> viewState.editComment(id)
            CommentAction.DELETE -> withComment(id) { viewState.showDeleteDialog(DeleteQuestion(DeleteTarget.COMMENT, it.id)) }
            CommentAction.OPEN_PROFILE -> withComment(id) { onContentClicked(Type.USER, it.userId) }
            CommentAction.COPY_LINK -> viewState.copyLink(R.string.comment_title, "/comments/$id".appendHostIfNeed())
            CommentAction.REPORT -> withComment(id) { viewState.showReports(ReportTarget(isComment = true, id = it.id), reportsOf(it)) }
        }
    }

    fun onDeleteCancelled() = viewState.showDeleteDialog(null)

    fun onDeleteConfirmed(question: DeleteQuestion) {
        onDeleteCancelled()
        when (question.target) {
            DeleteTarget.COMMENT -> deleteComment(question.id)
            DeleteTarget.TOPIC -> deleteTopic(question.target, interactor.delete(question.id))
            DeleteTarget.REVIEW -> deleteTopic(question.target, interactor.deleteReview(question.id))
        }
    }

    private fun deleteComment(id: Long) {
        deleting += id
        showRows()
        //not dropped with the page: the user can leave right after this, and the comment still has to go
        commentInteractor.delete(id).subscribe({ onDeleteAnswer(id, it) }, { onDeleteAnswer(id, WriteResult.Failed(it)) })
    }

    //one that somebody else has deleted meanwhile is gone just the same
    private fun onDeleteAnswer(id: Long, result: WriteResult<Unit>) {
        deleting -= id
        if (result.isDeleted) {
            gone += id
            viewState.forgetEdit(id)
        } else {
            Log.e(TAG, "the comment $id was not deleted: $result")
            viewState.showErrorMessage(resourceProvider.getNotDeleted(DeleteTarget.COMMENT))
        }
        showRows()
    }

    ///////////////////////////////////////////////////////////////////////////
    // THE TOPIC'S AUTHOR (F3 §6.5), and an admin of its club
    ///////////////////////////////////////////////////////////////////////////

    private fun ownRow(): TopicOwnRow? {
        val userId = userInteractor.getSignedInUserId() ?: return null
        val isClubAdmin = club?.isAdmin == true
        val canEdit = canEditTopic(topic, userId, isClubAdmin)
        val canEditOnSite = topic.user.id == userId && topicEditPage(topic) != null
        val canDelete = canDeleteTopic(topic, userId, isClubAdmin)
        return if (canEdit || canEditOnSite || canDelete) TopicOwnRow(canEdit, canEditOnSite, canDelete, isTopicBeingDeleted) else null
    }

    //the review that the topic is of; null for another topic
    private val reviewId: Long?
        get() = topic.linkedId.takeIf { topic.type == TopicType.REVIEW }

    fun onEditClicked() {
        val reviewId = reviewId
        if (reviewId == null) router.navigateTo(Screens.EDIT_TOPIC, id)
        else router.navigateTo(Screens.EDIT_REVIEW, EditReviewNavigationData(
                OwnReview(reviewId, id, reviewedTitle(topic.url)?.let { ReviewedTitle(it.type, it.id) }),
                //both come after the post, or do not come
                reviewed?.linked?.name ?: reviewedName(topic.title),
                (card as? CardState.Loaded)?.card?.opinion
        ))
    }

    fun onEditOnSiteClicked() = onOpenWeb(topicEditPage(topic))

    fun onDeleteTopicClicked() {
        val reviewId = reviewId
        viewState.showDeleteDialog(
                if (reviewId != null) DeleteQuestion(DeleteTarget.REVIEW, reviewId) else DeleteQuestion(DeleteTarget.TOPIC, id)
        )
    }

    //not dropped with the page, as a comment's
    private fun deleteTopic(target: DeleteTarget, request: Single<WriteResult<Unit>>) {
        isTopicBeingDeleted = true
        showRows()
        request.subscribe({ onTopicDeleteAnswer(target, it) }, { onTopicDeleteAnswer(target, WriteResult.Failed(it)) })
    }

    //one that is gone already is deleted just the same
    private fun onTopicDeleteAnswer(target: DeleteTarget, result: WriteResult<Unit>) {
        isTopicBeingDeleted = false
        if (result.isDeleted) {
            viewState.showErrorMessage(resourceProvider.getDeleted(target))
            //the user can have left this page, or opened another over it: then the page to close is not this one
            if (attachedViews.isEmpty()) showGone() else onBackPressed()
        } else {
            Log.e(TAG, "the topic $id was not deleted: $result")
            viewState.showErrorMessage(resourceProvider.getNotDeleted(target))
            showRows()
        }
    }

    ///////////////////////////////////////////////////////////////////////////
    // «НА МОДЕРАЦИЮ» (F3 §4.3, §6.6): the sheet, the dialog, the report
    ///////////////////////////////////////////////////////////////////////////

    /** ⋮ «На модерацию». */
    fun onReportTopicClicked() = viewState.showReports(
            ReportTarget(isComment = false, id = id),
            listOfNotNull(ReportAction.RULES, ReportAction.SPOILER, ReportAction.NOT_REVIEW.takeIf { topic.type == TopicType.REVIEW })
    )

    //as the site offers them. In a club only the law counts, not the site's rules
    private fun reportsOf(comment: CommentViewModel): List<ReportAction> {
        val type = if (::topic.isInitialized) topic.type else null
        if (type in CLUB_TOPICS) return listOf(ReportAction.LAWS)
        return listOfNotNull(
                ReportAction.RULES,
                ReportAction.SPOILER,
                if (comment.isOfftopic) ReportAction.NOT_OFFTOPIC else ReportAction.OFFTOPIC,
                ReportAction.REVIEW.takeIf { type in TITLE_TOPICS }
        )
    }

    /** A tap on a comment's «оффтоп» (S7 §3.2). */
    fun onMarkClicked(comment: CommentViewModel) {
        if (!userInteractor.isSignedIn() || comment.isBeingDeleted) return
        askToReport(ReportAction.NOT_OFFTOPIC, ReportTarget(isComment = true, id = comment.id), comment.userId, comment.dateCreated)
    }

    fun onReportChosen(action: ReportAction, target: ReportTarget) {
        when {
            target.isComment -> withComment(target.id) { askToReport(action, target, it.userId, it.dateCreated) }
            //else a sheet that Android brought back before the topic is here
            ::topic.isInitialized -> askToReport(action, target, topic.user.id, topic.dateCreated)
        }
    }

    private fun askToReport(action: ReportAction, target: ReportTarget, authorId: Long, dateCreated: DateTime) {
        val isAtOnce = authorId == userInteractor.getSignedInUserId() && dateCreated.plusMinutes(OWN_CHANGE_MINUTES).isAfterNow
        viewState.showReportDialog(ReportQuestion(action, target, isAtOnce && action.atOnceText != null))
    }

    fun onReportCancelled() = viewState.showReportDialog(null)

    fun onReportConfirmed(question: ReportQuestion) {
        viewState.showReportDialog(null)
        //not dropped with the page, as a delete
        reportInteractor.send(question.action.kind, question.target, question.reason.trim().ifEmpty { null })
                .subscribe({ onReportAnswer(question, it) }, { onReportAnswer(question, WriteResult.Failed(it)) })
    }

    private fun onReportAnswer(question: ReportQuestion, result: WriteResult<ReportAnswer>) {
        when (result) {
            is WriteResult.Done -> onReported(question, result.value)
            is WriteResult.TargetGone -> if (question.target.isComment) onCommentGone(question.target.id) else showGone()
            else -> {
                Log.e(TAG, "the report ${question.action} on ${question.target} was not sent: $result")
                viewState.showErrorMessage(resourceProvider.reportFailed)
            }
        }
    }

    private fun onReported(question: ReportQuestion, answer: ReportAnswer) {
        val isOfftopic = answer.isOfftopic
        when {
            isOfftopic != null -> {
                showMark(answer.changedIds + question.target.id, isOfftopic)
                //the mark is not as asked for: the moderators will decide
                if (isOfftopic != (question.action == ReportAction.OFFTOPIC)) viewState.showErrorMessage(resourceProvider.reportSent)
            }
            //the comment is a review now, and its replies went with it; or the review is a comment, and this topic is gone (P15-T5 Q19).
            //The answer does not say so: it is the same when the moderators will decide
            question.isAtOnce -> onRefresh()
            else -> viewState.showErrorMessage(resourceProvider.reportSent)
        }
    }

    private fun showMark(ids: List<Long>, isOfftopic: Boolean) {
        shownComments().filter { it.id in ids }.forEach { edited[it.id] = commentConverter.withMark(it, isOfftopic) }
        showRows()
    }

    /** [quoted]: the whole comment with its tags, or the words selected in it. */
    fun onCommentQuoted(comment: CommentViewModel, quoted: String) = viewState.quote(
            QuoteSource(isComment = true, id = comment.id, userId = comment.userId, nickname = comment.userData.user.nickname),
            quoted,
            comment.isOfftopic
    )

    /** The words selected in the topic's own post. */
    fun onPostQuoted(quoted: String) = viewState.quote(
            QuoteSource(isComment = false, id = topic.id, userId = topic.user.id, nickname = topic.user.nickname),
            quoted,
            isFromOfftopic = false
    )

    //not among the rows only for a sheet that Android brought back before they are loaded (S7 §6.4)
    private fun withComment(id: Long, act: (CommentViewModel) -> Unit) {
        val shown = shownComments().find { it.id == id }
        if (shown != null) {
            act(shown)
            return
        }
        commentLoad.start {
            commentInteractor.getComment(id)
                    .observeOn(Schedulers.computation())
                    .map { commentConverter.convertComment(it) }
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe({ act(it) }, {
                        if (isNotFound(it)) viewState.showErrorMessage(resourceProvider.getDeleted(DeleteTarget.COMMENT))
                        else showErrorText(it)
                    })
        }
    }

    //oldest first
    private fun shownComments(): List<CommentViewModel> {
        val loaded = comments.mapTo(HashSet()) { it.id }
        return (comments.asReversed() + posted.filterNot { it.id in loaded })
                .filterNot { it.id in gone }
                .map { edited[it.id] ?: it }
                .map {
                    val isBeingDeleted = it.id in deleting
                    if (it.isBeingDeleted == isBeingDeleted) it else it.copy(isBeingDeleted = isBeingDeleted)
                }
    }

    //the comments' HTML is read on a background thread (P8-T4 plan §3.2)
    private fun loadComments(page: Int): Single<Page<CommentViewModel>> =
            commentInteractor.getList(id, CommentableType.TOPIC, page)
                    .observeOn(Schedulers.computation())
                    .map { it.map(commentConverter::apply) }
                    .observeOn(AndroidSchedulers.mainThread())

    fun onMoreClicked() {
        paginator?.loadNewPage()
    }

    /** «Повторить» in the place of a part of the page, or what stands there instead ([BlockErrorAction]). */
    fun onRetryBlock(block: TopicBlock) {
        when (block) {
            TopicBlock.REVIEW -> onCardAction()
            TopicBlock.COMMENTS -> if (comments.isEmpty()) paginator?.refresh() else paginator?.loadNewPage()
        }
    }

    override val shownTopicId: Long?
        get() = id

    //a mention of this very topic (a `[topic]` tag, a quote of its post): its top, not the topic again
    //(the user, 2026-11-09, P8-T4 Q15)
    override fun onLinkClicked(target: LinkTarget) {
        if (target is LinkTarget.Screen && target.type == Type.TOPIC && target.id == id) viewState.scrollToTop()
        else super.onLinkClicked(target)
    }

    override val galleryName: String
        get() = if (::topic.isInitialized) topic.title else ""

    /**
     * The whole page in reading order: the post's rows, with its author's buttons under its tags (its text one row a part, so a
     * long post is built as it scrolls in: P8-T4 Q29), «Комментарии», then «Загрузить ещё» while older comments are left, with grey
     * comments under it while they load, or the line of a page that did not, then the comments, oldest first, and the
     * user's own one on its way.
     */
    private fun showRows() {
        val post = post ?: return
        val rows = ArrayList<Any>(post.rows.size + comments.size + 8)
        val headEnd = post.rows.indexOfLast { it is TopicUserViewModel || it is TopicTagsRow }
        post.rows.forEachIndexed { index, row ->
            when {
                row === TopicLinkedSkeletonRow -> rows.add(reviewed ?: row)
                row === TopicVotesSkeletonRow -> rows.add(votesRow())
                row is TopicTagsRow -> rows.add(withLateTags(row))
                row is TopicGroupsRow -> {
                    //the topic loaded again can have fewer groups
                    val chosen = chosenGroup.coerceAtMost(row.groups.lastIndex)
                    rows.add(row.copy(chosen = chosen))
                    rows.addAll(row.groups[chosen].rows)
                }
                else -> rows.add(row)
            }
            if (index == headEnd) {
                if (isIgnored == true && row !is TopicTagsRow) rows.add(TopicTagsRow(listOf(converter.ignoredTag), emptyList()))
                ownRow()?.let { rows.add(it) }
            }
        }
        rows.add(CommentsHeaderRow(post.commentsCount))
        val shown = shownComments()
        val more = moreText(post.commentsCount)
        when {
            areCommentsLoading -> {
                //the button stays where it was tapped
                if (more != null) rows.add(CommentsMoreRow(more, isLoading = true))
                repeat(if (comments.isEmpty()) FIRST_SKELETONS else PAGE_SKELETONS) { rows.add(CommentSkeletonRow) }
            }
            haveCommentsFailed -> rows.add(BlockErrorRow(TopicBlock.COMMENTS, R.string.topic_comments_failed))
            more != null -> rows.add(CommentsMoreRow(more, isLoading = false))
            shown.isEmpty() && sending == null -> rows.add(NoCommentsRow)
        }
        rows.addAll(shown)
        sending?.let { rows.add(it) }
        viewState.showRows(rows)
    }

    //those that the post's own answer does not have, in the site's order
    private fun withLateTags(row: TopicTagsRow): TopicTagsRow {
        val opinion = (card as? CardState.Loaded)?.let { converter.convertOpinion(it.card.opinion) }
        return row.copy(
                tags = row.tags + listOfNotNull(opinion) + converter.convertMarks(marks) + listOfNotNull(converter.ignoredTag.takeIf { isIgnored == true }),
                isOpinionLoading = row.isOpinionLoading && card is CardState.Loading
        )
    }

    private fun votesRow(): Any = when (val state = card) {
        is CardState.Loading -> TopicVotesSkeletonRow
        is CardState.Loaded -> TopicVotesRow(TopicVotesViewModel(state.card.votesFor, state.card.votesAgainst))
        is CardState.Failed -> BlockErrorRow(TopicBlock.REVIEW, state.text, BlockErrorAction.RETRY.takeIf { state.canRetry })
        is CardState.Closed -> BlockErrorRow(TopicBlock.REVIEW, textOf(state.reason), state.reason.action)
    }

    @StringRes
    private fun textOf(reason: ClosedPageReason): Int = when (reason) {
        ClosedPageReason.GUEST -> R.string.review_sign_in
        ClosedPageReason.SITE_LOGIN -> R.string.review_site_login
        ClosedPageReason.SITE_SETTINGS -> R.string.review_site_censored
    }

    /**
     * «Загрузить ещё 20 из N», or «Загрузить ещё N» for the last page; null when every comment is loaded. Counted from the
     * post's total, so only once the post is here: comments that came first counted 0 and hid it for good
     * (P7-T5 Q96).
     */
    private fun moreText(total: Long): String? {
        val left = total - comments.size
        if (comments.isEmpty() || areAllLoaded || left <= 0) return null
        return resourceProvider.getCommentsMoreText(Constants.COMMENTS_LIMIT, left.toInt())
    }

    ///////////////////////////////////////////////////////////////////////////
    // THE COMMENTS' PAGES (PageOffsetPaginator)
    ///////////////////////////////////////////////////////////////////////////

    //the post owns the screen: the comments only fill their own rows, and so do their errors.
    //An empty or failed comments load used to hide the whole post (BUGS #38)
    //A page repeats the end of the one before it when comments were written in between
    override fun showData(show: Boolean, data: List<CommentViewModel>) {
        comments = data.distinctBy { it.id }
        areCommentsLoading = false
        haveCommentsFailed = false
        areAllLoaded = false
        showRows()
    }

    override fun onAllData() {
        areAllLoaded = true
        showRows()
    }

    override fun showEmptyProgress(show: Boolean) {
        areCommentsLoading = show
        showRows()
    }

    override fun showPageProgress(show: Boolean) = showEmptyProgress(show)

    //«Нет комментариев» stands wherever there are none
    override fun showEmptyView(show: Boolean) = Unit

    //onRefresh loads the first page again with the topic, and hands it over (PageOffsetPaginator.restart)
    override fun showRefreshProgress(show: Boolean) = Unit

    //the line says what did not load, the message why; without the post there is no line, and the post has a message of its own
    override fun showEmptyError(show: Boolean, throwable: Throwable?) {
        haveCommentsFailed = show
        showRows()
        if (throwable != null && post != null) showErrorText(throwable)
    }

    override fun showPageError(show: Boolean, throwable: Throwable?) = showEmptyError(show, throwable)

    override fun showError(throwable: Throwable) = showErrorText(throwable)

    private sealed class CardState {
        object Loading : CardState()
        class Loaded(val card: ReviewCard) : CardState()

        /** Not [canRetry]: it is not in the author's list. */
        class Failed(@StringRes val text: Int, val canRetry: Boolean) : CardState()

        /** The author's profile is 18+. */
        class Closed(val reason: ClosedPageReason) : CardState()
    }

    private companion object {
        const val TAG = "TopicPresenter"
        const val HTTP_NOT_FOUND = 404
        const val FIRST_PAGE = 1

        //how long the server lets an author change the mark of their comment, or make it a review, without the moderators
        const val OWN_CHANGE_MINUTES = 5

        val CLUB_TOPICS = setOf(TopicType.CLUB, TopicType.CLUB_PAGE, TopicType.CLUB_USER)

        /** The accounts the site itself writes from: news, a title's discussion (archived `user.rb`, BOT_IDS). */
        val SITE_BOTS = setOf(13L, 14L, 15L, 16L, 1680L, 2357L, 6942L)

        /** A title's own discussion: a comment there can be a review. */
        val TITLE_TOPICS = setOf(TopicType.ANIME, TopicType.MANGA, TopicType.RANOBE)

        //how many grey comments stand for the first page, and for an older one over those that are there
        const val FIRST_SKELETONS = 2
        const val PAGE_SKELETONS = 3
    }
}
