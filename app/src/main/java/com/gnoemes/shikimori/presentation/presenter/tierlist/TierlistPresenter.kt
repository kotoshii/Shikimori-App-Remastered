package com.gnoemes.shikimori.presentation.presenter.tierlist

import android.util.Log
import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.domain.search.SearchInteractor
import com.gnoemes.shikimori.domain.tierlist.TierlistInteractor
import com.gnoemes.shikimori.domain.topic.TopicInteractor
import com.gnoemes.shikimori.domain.user.UserInteractor
import com.gnoemes.shikimori.entity.app.domain.exceptions.CensoredPageException
import com.gnoemes.shikimori.entity.app.domain.exceptions.ServiceCodeException
import com.gnoemes.shikimori.entity.common.domain.Screens
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.rates.domain.RateStatus
import com.gnoemes.shikimori.entity.tierlist.domain.Tierlist
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistEntry
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistNavigationData
import com.gnoemes.shikimori.entity.tierlist.presentation.BoardOwner
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistBlock
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistContent
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistResultsNavigationData
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistSkeletonRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistTopicViewModel
import com.gnoemes.shikimori.entity.topic.domain.TopicNavigationData
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.presenter.tierlist.converter.TierlistRowsConverter
import com.gnoemes.shikimori.presentation.view.tierlist.TierlistView
import com.gnoemes.shikimori.utils.appendHostIfNeed
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.functions.BiFunction
import io.reactivex.schedulers.Schedulers
import java.net.URLEncoder
import javax.inject.Inject

/**
 * A tierlist with one user's board. The site's page has the board, where all the users have put the entries, who they are and
 * which topic is the tierlist's; the api has that topic and the names and the posters of the entries. The page shows once all
 * three have answered: without the site's page there is nothing to show, while the other two have a line in their place when
 * they fail.
 *
 * A signed-in user can switch between their own board and the author's: each is a page of the site of its own, loaded when it
 * is first asked for.
 */
@InjectViewState
class TierlistPresenter @Inject constructor(
        private val interactor: TierlistInteractor,
        private val topicInteractor: TopicInteractor,
        private val searchInteractor: SearchInteractor,
        private val userInteractor: UserInteractor,
        private val converter: TierlistRowsConverter
) : BaseNetworkPresenter<TierlistView>() {

    lateinit var data: TierlistNavigationData

    //the page that loaded last, for all but its board; null until one has loaded
    private var tierlist: Tierlist? = null

    //the pages by the users whose boards they have
    private val boards = HashMap<Long, Tierlist>()
    //null until the author is known, for a guest who comes from a link
    private var boardUserId: Long? = null
    private var hasBoardFailed = false

    //null until the topic has loaded, for anyone who comes from a link
    private var authorId: Long? = null

    private var entries: Map<Long, TierlistEntry>? = null
    //the ids that the names were asked for
    private var namedIds: Set<Long> = emptySet()

    private var topic: TierlistTopicViewModel? = null
    private var statuses: Map<Long, RateStatus> = emptyMap()
    private var isPoolOpen = false

    //the signed-in user the page was loaded for; null for a guest
    private var loadedFor: Long? = null

    private var isRefreshing = false

    //the site has refused the page as 18+: a new sign-in can open it
    private var isRefused = false

    //the user has gone to the site to fill the board
    private var isBoardOld = false

    private val pageLoad = loadSlot()
    private val statusLoad = loadSlot()

    private val board: Tierlist?
        get() = boardUserId?.let { boards[it] }

    private val owner: BoardOwner
        get() = when (boardUserId) {
            loadedFor -> BoardOwner.ME
            authorId -> BoardOwner.AUTHOR
            else -> BoardOwner.OTHER
        }

    //the page of a user from «Заполнили» shows only that user's board
    private val hasSwitch: Boolean
        get() = data.userId == null && loadedFor != null && authorId != null && loadedFor != authorId

    /** The tierlist on the site with the board of the site's own user: the one to fill and to vote on. */
    private val siteUrl: String
        get() = "/tierlists/${data.id}".appendHostIfNeed()

    override val galleryName: String
        get() = tierlist?.name.orEmpty()

    ///////////////////////////////////////////////////////////////////////////
    // LOADING
    ///////////////////////////////////////////////////////////////////////////

    /** The whole page from its skeleton: also «Повторить» on the error view, and for another user. */
    override fun initData() {
        loadedFor = userInteractor.getSignedInUserId()
        authorId = authorId ?: data.authorId
        boardUserId = data.userId ?: loadedFor ?: authorId
        clearPages()
        entries = null
        topic = null
        statuses = emptyMap()
        isRefused = false
        isBoardOld = false
        statusLoad.cancel()

        viewState.onHideLoading()
        viewState.hideNetworkView()
        viewState.showContent(true)
        viewState.showAuthorLists(false)
        viewState.showRows(listOf(TierlistSkeletonRow))
        load()
    }

    override fun onViewReattached() {
        when {
            loadedFor != userInteractor.getSignedInUserId() || isRefused -> initData()
            isBoardOld -> onRefresh()
            //one can have changed on the page of a title
            else -> loadStatuses()
        }
    }

    /** What is on screen stays until the answers come. */
    fun onRefresh() {
        if (loadedFor != userInteractor.getSignedInUserId()) initData()
        else {
            isBoardOld = false
            load(isRefresh = true)
        }
    }

    /** Loads what is missing on the page with the board that is chosen now. [isRefresh]: all of it, also what is there. */
    private fun load(isRefresh: Boolean = false) {
        isRefreshing = isRefresh
        hasBoardFailed = false
        //a board that is not there yet has its skeleton, else the circle says that something loads
        showPage()
        pageLoad.start {
            if (board != null) viewState.onShowLoading()
            findBoardUser()
                    .flatMap(this::getBoard)
                    .flatMap { page ->
                        Single.zip(getEntries(page), getTopic(page), BiFunction { entries, topic -> Triple(page, entries, topic) })
                    }
                    .subscribe({ (page, entries, topic) -> onLoaded(page, entries, topic) }, this::onFailed)
        }
    }

    //a guest gets the author's board, and a link does not name the author: only the topic does, and only the tierlist's own
    //page names the topic
    private fun findBoardUser(): Single<Long> = boardUserId?.let { Single.just(it) }
            ?: interactor.getTierlist(data.id, null, data.isCensored)
                    .flatMap { loadTopic(it.topicId) }
                    .map { loaded ->
                        topic = loaded
                        loaded.author.user.id.also { boardUserId = it }
                    }

    private fun getBoard(userId: Long): Single<Tierlist> =
            board.takeUnless { isRefreshing }?.let { Single.just(it) } ?: interactor.getTierlist(data.id, userId, data.isCensored)

    //every board has the same entries, unless the author has changed the tierlist in between
    private fun getEntries(page: Tierlist): Single<Result<Map<Long, TierlistEntry>>> =
            entries.takeUnless { isRefreshing || namedIds != page.entries.toSet() }?.let { Single.just(Result.success(it)) }
                    ?: interactor.getEntries(page.type, page.entries).toResult()

    private fun getTopic(page: Tierlist): Single<Result<TierlistTopicViewModel>> =
            topic.takeUnless { isRefreshing }?.let { Single.just(Result.success(it)) } ?: loadTopic(page.topicId).toResult()

    private fun loadTopic(id: Long): Single<TierlistTopicViewModel> =
            topicInteractor.getDetails(id)
                    .observeOn(Schedulers.computation())
                    .map(converter::convertTopic)
                    .observeOn(AndroidSchedulers.mainThread())

    private fun <T : Any> Single<T>.toResult(): Single<Result<T>> = map { Result.success(it) }.onErrorReturn { Result.failure(it) }

    private fun onLoaded(tierlist: Tierlist, entries: Result<Map<Long, TierlistEntry>>, topic: Result<TierlistTopicViewModel>) {
        val failure = entries.exceptionOrNull() ?: topic.exceptionOrNull()
        //the topic's request can end the sign-in, and the board is that user's
        if (loadedFor != userInteractor.getSignedInUserId()) {
            failure?.let(this::showSignedOutMessage)
            initData()
            return
        }

        val hadPage = this.tierlist != null
        //the other board is as old as what the refresh has replaced
        if (isRefreshing) boards.clear()
        isRefreshing = false
        boardUserId?.let { boards[it] = tierlist }
        this.tierlist = tierlist
        //a refresh that failed in part leaves what was there
        entries.onSuccess {
            this.entries = it
            namedIds = tierlist.entries.toSet()
        }
        this.topic = topic.getOrNull() ?: this.topic
        authorId = authorId ?: this.topic?.author?.user?.id
        logFailure("the names", entries)
        logFailure("the topic", topic)

        viewState.onHideLoading()
        viewState.showAuthorLists(this.topic != null)
        showPage()
        if (hadPage && failure != null) showRefreshError(failure)
        loadStatuses()
    }

    private fun onFailed(throwable: Throwable) {
        Log.e(TAG, "tierlist ${data.id} did not load", throwable)
        viewState.onHideLoading()
        isRefreshing = false

        //only the board that was chosen now is missing: the rest of the page is there
        if (tierlist != null && board == null) {
            hasBoardFailed = true
            showPage()
            showRefreshError(throwable)
            return
        }

        isRefused = throwable is CensoredPageException
        val isGone = (throwable as? ServiceCodeException)?.serviceCode == HTTP_NOT_FOUND
        when {
            isRefused || isGone -> {
                //nothing to go back to
                clearPages()
                viewState.showContent(false)
                viewState.showUnavailable(isRefused, canSignIn = isRefused && loadedFor != null)
            }
            tierlist != null -> showRefreshError(throwable)
            else -> {
                //also for a page that could not be read, which has no message
                viewState.showContent(false)
                viewState.showNetworkView()
                errorMessage(throwable)?.let(viewState::showErrorMessage)
            }
        }
    }

    private fun showRefreshError(throwable: Throwable) {
        val message = errorMessage(throwable)
        if (message != null) viewState.showErrorMessage(message) else viewState.showRefreshFailed()
    }

    private fun logFailure(what: String, result: Result<*>) {
        result.exceptionOrNull()?.let { Log.e(TAG, "$what of tierlist ${data.id} did not load", it) }
    }

    private fun clearPages() {
        tierlist = null
        boards.clear()
        hasBoardFailed = false
        isRefreshing = false
    }

    /** «Повторить» in the place of a part of the page: loads all that is missing, the other part too. */
    fun onRetryMissing() = load()

    /** «Ваш» or «Автора». */
    fun onBoardChosen(owner: BoardOwner) {
        if (owner == this.owner) return
        boardUserId = (if (owner == BoardOwner.AUTHOR) authorId else loadedFor) ?: return
        when {
            //it goes on, for the board that is chosen now
            isRefreshing -> load(isRefresh = true)
            board != null -> {
                pageLoad.cancel()
                viewState.onHideLoading()
                hasBoardFailed = false
                showPage()
            }
            else -> load()
        }
    }

    //none for a guest, with no request. Without them the posters have no badges: not worth a message
    private fun loadStatuses() {
        val type = tierlist?.type ?: return
        if (type !in TITLES) return
        statusLoad.start {
            searchInteractor.getMyStatuses(type).subscribe({
                statuses = it
                showPage()
            }, { Log.w(TAG, "the list statuses were not read", it) })
        }
    }

    private fun showPage() {
        val tierlist = tierlist ?: return
        viewState.showRows(converter.convert(TierlistContent(
                tierlist, board, hasBoardFailed, owner, hasSwitch, entries, topic, isGuest = loadedFor == null, statuses, isPoolOpen)))
    }

    ///////////////////////////////////////////////////////////////////////////
    // UI ACTIONS
    ///////////////////////////////////////////////////////////////////////////

    fun onPoolClicked() {
        isPoolOpen = !isPoolOpen
        showPage()
    }

    /** The › of «Топ участников» and of «Заполнили». */
    fun onBlockOpened(block: TierlistBlock) {
        when (block) {
            TierlistBlock.RESULTS -> openResults()
            TierlistBlock.FILLERS -> router.navigateTo(Screens.TIERLIST_FILLERS, data.copy(authorId = authorId))
            else -> Unit
        }
    }

    private fun openResults() {
        val results = converter.convertResults(tierlist ?: return, entries ?: return)
        router.navigateTo(Screens.TIERLIST_RESULTS, TierlistResultsNavigationData(results, board?.url ?: siteUrl))
    }

    /** That user's board. */
    fun onFillerClicked(userId: Long) = router.navigateTo(Screens.TIERLIST, data.copy(userId = userId, authorId = authorId))

    fun onDiscussionClicked() {
        tierlist?.let { router.navigateTo(Screens.TOPIC_DETAILS, TopicNavigationData(it.topicId, marks = it.marks)) }
    }

    fun onRateClicked() = onOpenWeb(siteUrl)

    fun onFillClicked() {
        isBoardOld = true
        onOpenWeb(siteUrl)
    }

    /** The board on screen; before it has loaded, only the tierlist. */
    fun onOpenSite() = onOpenWeb(board?.url ?: siteUrl)

    fun onShare() = router.navigateTo(Screens.SHARE, board?.url ?: siteUrl)

    fun onAuthorListsClicked() {
        val author = topic?.author?.user ?: return
        onOpenWeb("/${URLEncoder.encode(author.nickname, "utf-8")}/tierlists".appendHostIfNeed())
    }

    private companion object {
        const val TAG = "Tierlist"
        const val HTTP_NOT_FOUND = 404

        /** What a user's list can hold. */
        val TITLES = setOf(Type.ANIME, Type.MANGA, Type.RANOBE)
    }
}
