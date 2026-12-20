package com.gnoemes.shikimori.presentation.presenter.home

import android.util.Log
import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.domain.topic.ContentTopicsInteractor
import com.gnoemes.shikimori.domain.topic.TopicInteractor
import com.gnoemes.shikimori.domain.user.UserInteractor
import com.gnoemes.shikimori.entity.common.domain.FilterItem
import com.gnoemes.shikimori.entity.common.domain.Screens
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.BlockErrorRow
import com.gnoemes.shikimori.entity.common.presentation.BlockHeaderRow
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.home.domain.HomeBlock
import com.gnoemes.shikimori.entity.home.domain.HomeTile
import com.gnoemes.shikimori.entity.home.presentation.HomeTilesRow
import com.gnoemes.shikimori.entity.main.BottomScreens
import com.gnoemes.shikimori.entity.search.presentation.SearchNavigationData
import com.gnoemes.shikimori.entity.search.presentation.SearchPayload
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicListType
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicCompactCardSkeleton
import com.gnoemes.shikimori.entity.topic.presentation.TopicSiteFormRow
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.presenter.topic.converter.TopicViewModelConverter
import com.gnoemes.shikimori.presentation.view.home.HomeView
import com.gnoemes.shikimori.utils.appendHostIfNeed
import com.gnoemes.shikimori.utils.errorRes
import com.gnoemes.shikimori.utils.nameRes
import com.gnoemes.shikimori.utils.siteForm
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import org.joda.time.DateTime
import javax.inject.Inject

/**
 * «Главная»: a page of blocks, sent to the view whole, as one list of rows. Each [HomeBlock] loads on its own: its skeleton
 * until then, «Повторить» in its place when it failed, and its old content when only a refresh did. The error view takes
 * the page when no block has loaded.
 */
@InjectViewState
class HomePresenter @Inject constructor(
        private val shortcutsProvider: CatalogShortcutsProvider,
        private val topicInteractor: TopicInteractor,
        private val contentInteractor: ContentTopicsInteractor,
        private val userInteractor: UserInteractor,
        private val topicConverter: TopicViewModelConverter
) : BaseNetworkPresenter<HomeView>() {

    private sealed class BlockState {
        object Loading : BlockState()
        object Failed : BlockState()
        class Loaded(val rows: List<Any>) : BlockState()
    }

    private val states = mutableMapOf<HomeBlock, BlockState>()
    private val slots = HomeBlock.values().associateWith { loadSlot() }

    //the blocks whose requests have not ended yet
    private val running = mutableSetOf<HomeBlock>()

    //the user asked for the page again: the circle is on until every block is done
    private var isRefreshing = false

    //of the blocks that ended since the last time none was running
    private var lastError: Throwable? = null

    //whether the page was loaded for a guest: the api leaves out the topics that the account's 18+ setting hides
    private var loadedForGuest = false

    private val isGuest: Boolean
        get() = !userInteractor.isSignedIn()

    private val isNothingLoaded: Boolean
        get() = states.values.none { it is BlockState.Loaded }

    ///////////////////////////////////////////////////////////////////////////
    // LOADING
    ///////////////////////////////////////////////////////////////////////////

    override fun initData() {
        loadedForGuest = isGuest
        HomeBlock.values().forEach { states[it] = BlockState.Loading }
        load(HomeBlock.values().toList())
    }

    //the seasons and the years in «Каталог» are today's, and the app can stay open for days
    override fun onViewReattached() = if (loadedForGuest != isGuest) initData() else showPage()

    /** A pull or ⟳. The blocks that are loading already go on. */
    fun onRefresh() {
        isRefreshing = true
        viewState.onShowLoading()
        load(HomeBlock.values().filter { it !in running })
    }

    fun onRetryBlock(block: HomeBlock) = load(listOf(block), isRetry = true)

    private fun load(blocks: List<HomeBlock>, isRetry: Boolean = false) {
        blocks.forEach { if (states[it] !is BlockState.Loaded) states[it] = BlockState.Loading }
        running += blocks
        //back from the error view, if it was there
        viewState.hideNetworkView()
        viewState.showContent(true)
        showPage()

        blocks.forEach { block ->
            slots.getValue(block).start {
                getRows(block).subscribe({ onLoaded(block, it) }, { onFailed(block, it, isRetry) })
            }
        }
    }

    private fun getRows(block: HomeBlock): Single<List<Any>> = when (block) {
        HomeBlock.NEWS -> topicInteractor.getList(ForumType.NEWS, 1, NEWS_COUNT)
                .map { it.items }
                .toCards(topicConverter::convertNewsCards)
        HomeBlock.HOT_TOPICS -> topicInteractor.getHotTopics(HOT_COUNT)
                .toCards(topicConverter::convertCompactCards)
        HomeBlock.CONTENT -> contentInteractor.getNewest()
                .toCards(topicConverter::convertCompactCards)
    }

    //the cards read the topics' HTML: off the main thread, as in the topic lists
    private fun Single<List<Topic>>.toCards(convert: (List<Topic>) -> List<TopicCardViewModel>): Single<List<Any>> =
            observeOn(Schedulers.computation())
                    .map<List<Any>> { convert(it) }
                    .observeOn(AndroidSchedulers.mainThread())

    private fun onLoaded(block: HomeBlock, rows: List<Any>) {
        states[block] = BlockState.Loaded(rows)
        onEnded(block)
    }

    private fun onFailed(block: HomeBlock, throwable: Throwable, isRetry: Boolean) {
        Log.e(TAG, "$block did not load", throwable)
        lastError = throwable
        if (states[block] !is BlockState.Loaded) states[block] = BlockState.Failed
        //with no network it fails at once and the same line stays: without a message the tap looks as if it did nothing.
        //A refresh that started meanwhile has a message of its own
        if (isRetry && !isRefreshing) showErrorText(throwable)
        onEnded(block)
    }

    private fun onEnded(block: HomeBlock) {
        running -= block
        showPage()
        if (running.isNotEmpty()) return

        val error = lastError
        if (isRefreshing) viewState.onHideLoading()
        if (error != null && isNothingLoaded) processErrors(error)
        else if (error != null && isRefreshing) viewState.showRefreshFailed()
        isRefreshing = false
        lastError = null
    }

    ///////////////////////////////////////////////////////////////////////////
    // ROWS
    ///////////////////////////////////////////////////////////////////////////

    private fun showPage() = viewState.showPage(listOf(
            BlockHeaderRow<HomeBlock>(R.string.home_catalog),
            shortcutsProvider.getRow(DateTime.now()),
            BlockHeaderRow<HomeBlock>(R.string.home_community),
            HomeTilesRow(HomeTile.values().toList())
    ) + HomeBlock.values().flatMap { blockRows(it) })

    private fun blockRows(block: HomeBlock): List<Any> {
        val content = contentRows(block)
        //nothing to show under the title
        if (content.isEmpty()) return emptyList()
        return listOf(BlockHeaderRow(block.nameRes, block)) + siteFormRows(block) + content
    }

    private fun contentRows(block: HomeBlock): List<Any> = when (val state = states.getValue(block)) {
        is BlockState.Loaded -> state.rows
        is BlockState.Loading -> skeletons(block)
        //the others can fail too, and the error view takes the page then: not a «Повторить» that goes away at once
        is BlockState.Failed -> if (isNothingLoaded && running.isNotEmpty()) skeletons(block) else listOf(BlockErrorRow(block, block.errorRes))
    }

    private fun skeletons(block: HomeBlock): List<Any> = when (block) {
        HomeBlock.NEWS -> List(NEWS_COUNT) { TopicCompactCardSkeleton(it, isNews = true) }
        HomeBlock.HOT_TOPICS -> List(HOT_COUNT) { TopicCompactCardSkeleton(it, isNews = false) }
        HomeBlock.CONTENT -> List(CONTENT_COUNT) { TopicCompactCardSkeleton(it, isNews = false) }
    }

    /** The site lets only a signed-in user fill in its form. */
    private fun siteFormRows(block: HomeBlock): List<Any> =
            if (block != HomeBlock.NEWS || isGuest) emptyList()
            else listOfNotNull(ForumType.NEWS.siteForm?.let { TopicSiteFormRow(it.name) })

    ///////////////////////////////////////////////////////////////////////////
    // TAPS
    ///////////////////////////////////////////////////////////////////////////

    fun onShortcutClicked(type: Type, filter: FilterItem) =
            router.navigateTo(BottomScreens.SEARCH, SearchNavigationData(SearchPayload(filter = filter), type))

    //tools/check_forums.py reads the forums from here too
    fun onTileClicked(tile: HomeTile) = when (tile) {
        HomeTile.FORUM -> router.navigateTo(Screens.FORUM)
        HomeTile.COLLECTIONS -> openTopics(ForumType.COLLECTIONS)
        HomeTile.CRITIQUES -> openTopics(ForumType.CRITIQUES)
        HomeTile.ARTICLES -> openTopics(ForumType.ARTICLES)
        HomeTile.RECOMMENDATIONS, HomeTile.TOP_ANIME -> onOpenWeb(tile.sitePath?.appendHostIfNeed())
    }

    /** The › of a block's title. */
    fun onBlockOpened(block: HomeBlock) = when (block) {
        HomeBlock.NEWS -> openTopics(ForumType.NEWS)
        HomeBlock.HOT_TOPICS -> openTopics(TopicListType.Hot)
        HomeBlock.CONTENT -> openTopics(TopicListType.Content)
    }

    fun onSiteFormClicked() {
        val form = ForumType.NEWS.siteForm ?: return

        //the app has signed the user out since the page was loaded
        if (isGuest) {
            viewState.showErrorMessage(commonResources.needAuth)
            initData()
            return
        }

        userInteractor.getMyUserId()
                .subscribe({ onOpenWeb(form.path(it).appendHostIfNeed()) }, this::showErrorText)
                .addToDisposables()
    }

    private fun openTopics(forum: ForumType) = openTopics(TopicListType.Forum(forum))

    private fun openTopics(type: TopicListType) = router.navigateTo(Screens.TOPICS, type)

    private companion object {
        const val TAG = "HomePresenter"

        const val NEWS_COUNT = 4
        const val HOT_COUNT = 3

        //without the contests, which are rare
        const val CONTENT_COUNT = 3
    }
}
