package com.gnoemes.shikimori.presentation.presenter.home

import android.util.Log
import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.home.HomeCopyStore
import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.domain.home.LastActivityInteractor
import com.gnoemes.shikimori.domain.home.OngoingsInteractor
import com.gnoemes.shikimori.domain.search.SearchInteractor
import com.gnoemes.shikimori.domain.topic.AnimeUpdatesInteractor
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
import com.gnoemes.shikimori.entity.home.domain.HomeContent
import com.gnoemes.shikimori.entity.home.domain.HomeCopy
import com.gnoemes.shikimori.entity.home.domain.HomeSettings
import com.gnoemes.shikimori.entity.home.domain.HomeTile
import com.gnoemes.shikimori.entity.home.domain.HomeViewer
import com.gnoemes.shikimori.entity.home.domain.LoadedBlock
import com.gnoemes.shikimori.entity.home.presentation.ActivityEmptyRow
import com.gnoemes.shikimori.entity.home.presentation.ActivitySkeletonRow
import com.gnoemes.shikimori.entity.home.presentation.HomeTilesRow
import com.gnoemes.shikimori.entity.home.presentation.OngoingsRow
import com.gnoemes.shikimori.entity.home.presentation.OngoingsSkeletonRow
import com.gnoemes.shikimori.entity.main.BottomScreens
import com.gnoemes.shikimori.entity.rates.domain.RateStatus
import com.gnoemes.shikimori.entity.search.presentation.SearchNavigationData
import com.gnoemes.shikimori.entity.search.presentation.SearchPayload
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicListType
import com.gnoemes.shikimori.entity.topic.domain.TopicNavigationData
import com.gnoemes.shikimori.entity.topic.presentation.AnimeUpdateSkeleton
import com.gnoemes.shikimori.entity.topic.presentation.TopicCompactCardSkeleton
import com.gnoemes.shikimori.entity.topic.presentation.TopicSiteFormRow
import com.gnoemes.shikimori.entity.topic.presentation.openingContests
import com.gnoemes.shikimori.entity.user.presentation.UserHistoryNavigationData
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.presenter.search.converter.SearchViewModelConverter
import com.gnoemes.shikimori.presentation.presenter.topic.converter.AnimeUpdateViewModelConverter
import com.gnoemes.shikimori.presentation.presenter.topic.converter.TopicViewModelConverter
import com.gnoemes.shikimori.presentation.view.home.HomeView
import com.gnoemes.shikimori.utils.appendHostIfNeed
import com.gnoemes.shikimori.utils.date.DateTimeConverter
import com.gnoemes.shikimori.utils.errorRes
import com.gnoemes.shikimori.utils.nameRes
import com.gnoemes.shikimori.utils.network.SiteAddress
import com.gnoemes.shikimori.utils.siteForm
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import org.joda.time.DateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * «Главная»: a page of blocks, sent to the view whole, as one list of rows. Each [HomeBlock] loads on its own: its skeleton
 * until then, «Повторить» in its place when it failed, and its old content when only a refresh did. The error view takes
 * the page when no block has loaded.
 *
 * The page opens with what it had the last time ([HomeCopyStore]). A block that is older than the user's choice loads again
 * each time the page shows, behind its old content, and says nothing when it fails.
 *
 * The blocks above «Каталог», which the screen shows first, load first.
 */
@InjectViewState
class HomePresenter @Inject constructor(
        private val shortcutsProvider: CatalogShortcutsProvider,
        private val ongoingsInteractor: OngoingsInteractor,
        private val activityInteractor: LastActivityInteractor,
        private val searchInteractor: SearchInteractor,
        private val topicInteractor: TopicInteractor,
        private val updatesInteractor: AnimeUpdatesInteractor,
        private val contentInteractor: ContentTopicsInteractor,
        private val userInteractor: UserInteractor,
        private val settingsSource: SettingsSource,
        private val copyStore: HomeCopyStore,
        private val titleConverter: SearchViewModelConverter,
        private val activityConverter: ActivityRowConverter,
        private val topicConverter: TopicViewModelConverter,
        private val updateConverter: AnimeUpdateViewModelConverter,
        private val dateTimeConverter: DateTimeConverter
) : BaseNetworkPresenter<HomeView>() {

    private sealed class BlockState {
        object Loading : BlockState()
        object Failed : BlockState()
        class Loaded(val block: LoadedBlock, val rows: List<Any>) : BlockState()
    }

    private val states = mutableMapOf<HomeBlock, BlockState>()
    private val slots = HomeBlock.values().associateWith { loadSlot() }

    //the blocks whose requests have not ended yet, those of [waiting] too
    private val running = mutableSetOf<HomeBlock>()

    //the blocks that start when those above «Каталог» have ended, and when their load was asked for. The requests leave one
    //after another (ShikimoriRateLimiter): the second one of «Моя активность» would stand behind all of theirs
    private val waiting = mutableMapOf<HomeBlock, DateTime>()

    //the time limit of that, then the ignored topics
    private val waitingFor = loadSlot()

    //the user asked for the page again: the circle is on until every block is done
    private var isRefreshing = false

    //of the blocks that ended since the last time none was running
    private var lastError: Throwable? = null

    private var loadedFor: HomeViewer? = null

    //the last page is being read from the phone, and nothing shows yet: skeletons would only flash
    private var isOpening = false
    private val opening = loadSlot()

    //a block has loaded since the page was saved
    private var isCopyOld = false

    //when the oldest block loaded; while a block is missing, the last such time
    private var updatedAt: DateTime? = null

    private val remaking = loadSlot()

    //the setting that «Обновления аниме», on screen or still loading, was asked with
    private var updatesWithEpisodes = false

    /** A guest has no activity. */
    private val blocks: List<HomeBlock>
        get() = HomeBlock.values().filter { it != HomeBlock.ACTIVITY || loadedFor?.isGuest == false }

    //the user's statuses of anime, the badges of the series: read again each time the page shows
    private var statuses: Map<Long, RateStatus> = emptyMap()
    private val statusLoad = loadSlot()

    private val isGuest: Boolean
        get() = !userInteractor.isSignedIn()

    private val viewer: HomeViewer
        get() = HomeViewer(userInteractor.getSignedInUserId(), settingsSource.allowR18Content, SiteAddress.domain)

    private val isNothingLoaded: Boolean
        get() = states.values.none { it is BlockState.Loaded }

    private val isTopLoading: Boolean
        get() = running.any { it.isAboveCatalog }

    ///////////////////////////////////////////////////////////////////////////
    // LOADING
    ///////////////////////////////////////////////////////////////////////////

    override fun initData() {
        reset()
        isOpening = true
        opening.start {
            copyStore.get(viewer)
                    .observeOn(Schedulers.computation())
                    .map { copy -> copy.blocks.mapValues { (block, loaded) -> BlockState.Loaded(loaded, toRows(block, loaded.content)) } }
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(this::open, {
                        Log.w(TAG, "the saved page was not read", it)
                        open(emptyMap())
                    }, { open(emptyMap()) })
        }
    }

    private fun open(saved: Map<HomeBlock, BlockState.Loaded>) {
        isOpening = false
        //they can be switched without this page: in the full list, by a restored backup
        updatesWithEpisodes = settingsSource.homeSettings.showEpisodes
        states += saved.filterValues {
            val content = it.block.content
            content !is HomeContent.Updates || content.withEpisodes == updatesWithEpisodes
        }
        showUpdateTime()
        loadOutdated()
    }

    override fun onRetry() = loadAnew()

    /** The whole page from its skeletons, as for another viewer: nothing of the old one stays. */
    private fun loadAnew() {
        reset()
        loadOutdated()
    }

    private fun reset() {
        loadedFor = viewer
        statuses = emptyMap()
        //what still loads is for another viewer, and may be a block that this one does not have
        slots.values.forEach { it.cancel() }
        waitingFor.cancel()
        waiting.clear()
        running.clear()
        lastError = null
        opening.cancel()
        isOpening = false
        isRefreshing = false
        viewState.onHideLoading()

        HomeBlock.values().forEach { states[it] = BlockState.Loading }
        updatedAt = null
        showUpdateTime()
    }

    override fun onViewReattached() {
        if (loadedFor != viewer) {
            loadAnew()
            return
        }
        //it shows the page itself
        if (isOpening) return
        //the seasons and the years in «Каталог» are today's, and the app can stay open for days
        showPage()
        showUpdateTime()
        remakeRows()
        //not behind the error view: it has its own «Повторить»
        if (isNothingLoaded) return
        loadSwitchedUpdates()
        loadOutdated()
    }

    /** A pull or ⟳. The blocks that are loading already go on. */
    fun onRefresh() {
        //the app has signed the user out since the page was loaded
        if (loadedFor != viewer || isOpening) {
            loadAnew()
            return
        }
        isRefreshing = true
        viewState.onShowLoading()
        loadPage(blocks.filter { it !in running })
    }

    fun onRetryBlock(block: HomeBlock) = if (loadedFor != viewer) loadAnew() else loadBlock(block, isRetry = true)

    fun onSettingsClicked() = viewState.showSettingsSheet(settingsSource.homeSettings)

    /** The page's age matters only the next time it shows. */
    fun onSettingsChanged(settings: HomeSettings) {
        settingsSource.homeSettings = settings
        //else the next load asks with the new setting anyway
        if (!isOpening && !isNothingLoaded) loadSwitchedUpdates()
    }

    //from its skeleton: the rows on screen are the other setting's
    private fun loadSwitchedUpdates() {
        if (updatesWithEpisodes == settingsSource.homeSettings.showEpisodes) return
        states[HomeBlock.UPDATES] = BlockState.Loading
        loadBlock(HomeBlock.UPDATES)
    }

    /** The blocks that are missing or too old, and what the user can have changed on another screen: a status, the activity. */
    private fun loadOutdated() {
        val now = DateTime.now()
        val outdated = blocks.filter { it !in running && isOutdated(it, now) }
        if (HomeBlock.ONGOINGS !in outdated) loadStatuses()
        loadPage(outdated)
    }

    private fun isOutdated(block: HomeBlock, now: DateTime): Boolean {
        if (block == HomeBlock.ACTIVITY) return true
        val settings = settingsSource.homeSettings
        return when (val state = states.getValue(block)) {
            is BlockState.Loading -> true
            is BlockState.Failed -> settings.isAutoRefreshOn
            is BlockState.Loaded -> settings.isAutoRefreshOn && settings.autoRefresh.isOutdated(state.block.loadedAt, now)
        }
    }

    /** The blocks above «Каталог» first, then the others: once those have ended, or after [WAIT_SECONDS]. */
    private fun loadPage(blocks: List<HomeBlock>) {
        val now = DateTime.now()
        showLoading(blocks)
        val (above, below) = blocks.partition { it.isAboveCatalog }
        above.forEach { start(it, now) }
        below.forEach { waiting[it] = now }

        if (!isTopLoading) startWaiting()
        else waitingFor.start {
            Completable.timer(WAIT_SECONDS, TimeUnit.SECONDS, AndroidSchedulers.mainThread()).subscribe { startWaiting() }
        }
    }

    /** One block that the user asked for: it waits for no other. */
    private fun loadBlock(block: HomeBlock, isRetry: Boolean = false) {
        showLoading(listOf(block))
        start(block, DateTime.now(), isRetry)
    }

    private fun showLoading(blocks: List<HomeBlock>) {
        blocks.forEach { if (states[it] !is BlockState.Loaded) states[it] = BlockState.Loading }
        running += blocks
        //back from the error view, if it was there
        viewState.hideNetworkView()
        viewState.showContent(true)
        showPage()
    }

    //the topic lists need the ignored topics: asked for along with the lists, that request leaves after most of theirs
    private fun startWaiting() {
        if (waiting.isEmpty()) return
        waitingFor.start {
            topicInteractor.loadIgnored().subscribe { waiting.toMap().forEach { (block, askedAt) -> start(block, askedAt) } }
        }
    }

    private fun start(block: HomeBlock, askedAt: DateTime, isRetry: Boolean = false) {
        waiting -= block
        if (block == HomeBlock.UPDATES) updatesWithEpisodes = settingsSource.homeSettings.showEpisodes
        slots.getValue(block).start {
            getContent(block)
                    //the cards read the topics' HTML: off the main thread, as in the topic lists
                    .observeOn(Schedulers.computation())
                    .map { BlockState.Loaded(LoadedBlock(it, askedAt), toRows(block, it)) }
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe({ onLoaded(block, it) }, { onFailed(block, it, isRetry) })
        }
        if (block == HomeBlock.ONGOINGS) loadStatuses()
    }

    private fun getContent(block: HomeBlock): Single<HomeContent> = when (block) {
        HomeBlock.ONGOINGS -> ongoingsInteractor.getRandom().map { HomeContent.Titles(it) }
        HomeBlock.ACTIVITY -> activityInteractor.getLast()
                .map<HomeContent> { HomeContent.Activity(it) }
                .toSingle(HomeContent.Activity(null))
        HomeBlock.NEWS -> topicInteractor.getFirst(ForumType.NEWS, NEWS_COUNT, NEWS_SPARE).map { toContent(it) }
        HomeBlock.HOT_TOPICS -> topicInteractor.getHotTopics(HOT_COUNT).map { toContent(it) }
        HomeBlock.UPDATES -> updatesInteractor.getNewest(UPDATES_COUNT).map { HomeContent.Updates(it, updatesWithEpisodes) }
        HomeBlock.CONTENT -> contentInteractor.getNewest().map { toContent(it) }
    }

    private fun toContent(topics: List<Topic>): HomeContent = HomeContent.Topics(topics.map { it.withoutText() })

    //none for a guest, with no request. Without them the cards have no badges: not worth a message
    private fun loadStatuses() = statusLoad.start {
        searchInteractor.getMyStatuses(Type.ANIME).subscribe({
            statuses = it
            addStatuses()
            showPage()
        }, { Log.w(TAG, "the list statuses were not read", it) })
    }

    //the statuses and the series come apart, in any order
    private fun addStatuses() {
        val shown = states[HomeBlock.ONGOINGS] as? BlockState.Loaded ?: return
        states[HomeBlock.ONGOINGS] = BlockState.Loaded(shown.block, toRows(HomeBlock.ONGOINGS, shown.block.content))
    }

    private fun onLoaded(block: HomeBlock, state: BlockState.Loaded) {
        //«Моя активность» loads each time the page shows, and is mostly the same: not worth a write then
        val old = (states[block] as? BlockState.Loaded)?.block?.content
        if (block != HomeBlock.ACTIVITY || state.block.content != old) isCopyOld = true
        states[block] = state
        if (block == HomeBlock.ONGOINGS) addStatuses()
        if (topicInteractor.takeIgnoredFailure()) viewState.showIgnoredTopicsFailed()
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
        if (!isTopLoading) startWaiting()
        if (running.isNotEmpty()) return

        showUpdateTime()
        save()

        val error = lastError
        if (isRefreshing) viewState.onHideLoading()
        if (error != null && isNothingLoaded) processErrors(error)
        else if (error != null && isRefreshing) viewState.showRefreshFailed()
        isRefreshing = false
        lastError = null
    }

    private fun loadedBlocks(): Map<HomeBlock, LoadedBlock> =
            states.mapNotNull { (block, state) -> (state as? BlockState.Loaded)?.let { block to it.block } }.toMap()

    //«Моя активность» is not counted in the page's time: it loads each time the page shows
    private fun showUpdateTime() {
        val counted = loadedBlocks() - HomeBlock.ACTIVITY
        if ((blocks - HomeBlock.ACTIVITY).all { it in counted }) updatedAt = counted.values.minOf { it.loadedAt }
        viewState.showUpdateTime(updatedAt?.let { dateTimeConverter.convertTimeOrDay(it) })
    }

    private fun save() {
        val viewer = loadedFor
        if (!isCopyOld || viewer == null) return

        isCopyOld = false
        //not one of the screen's loads: it goes on when the user leaves
        copyStore.save(HomeCopy(viewer, loadedBlocks())).subscribe({}, { Log.w(TAG, "the page was not saved", it) })
    }

    ///////////////////////////////////////////////////////////////////////////
    // ROWS
    ///////////////////////////////////////////////////////////////////////////

    private fun showPage() {
        val (above, below) = blocks.partition { it.isAboveCatalog }
        viewState.showPage(above.flatMap { blockRows(it) } + listOf(
                BlockHeaderRow<HomeBlock>(R.string.home_catalog),
                shortcutsProvider.getRow(DateTime.now()),
                BlockHeaderRow<HomeBlock>(R.string.home_community),
                HomeTilesRow(HomeTile.values().toList())
        ) + below.flatMap { blockRows(it) })
    }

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

    private fun toRows(block: HomeBlock, content: HomeContent): List<Any> = when (content) {
        is HomeContent.Titles ->
            if (content.items.isEmpty()) emptyList()
            else listOf(OngoingsRow(titleConverter.convertOngoings(content.items, statuses)))
        is HomeContent.Activity -> listOf(content.last?.let { activityConverter.convert(it) } ?: ActivityEmptyRow)
        is HomeContent.Topics -> when (block) {
            HomeBlock.NEWS -> topicConverter.convertNewsCards(content.items)
            HomeBlock.CONTENT -> topicConverter.convertCompactCards(content.items).openingContests(content.items)
            else -> topicConverter.convertCompactCards(content.items)
        }
        is HomeContent.Updates -> updateConverter.convert(content.items)
    }

    /** «2 часа назад» grows old while the page is away, and the titles' names follow a setting. */
    private fun remakeRows() = remaking.start {
        val shown = states.toMap()
        Single.fromCallable {
            shown.mapValues { (block, state) -> if (state is BlockState.Loaded) BlockState.Loaded(state.block, toRows(block, state.block.content)) else state }
        }
                .subscribeOn(Schedulers.computation())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ remade ->
                    //but for a block that has changed meanwhile
                    remade.forEach { (block, state) -> if (states[block] === shown[block]) states[block] = state }
                    showPage()
                }, { Log.w(TAG, "the rows were not made again", it) })
    }

    private fun skeletons(block: HomeBlock): List<Any> = when (block) {
        HomeBlock.ONGOINGS -> listOf(OngoingsSkeletonRow)
        HomeBlock.ACTIVITY -> listOf(ActivitySkeletonRow)
        HomeBlock.NEWS -> List(NEWS_COUNT) { TopicCompactCardSkeleton(it, isNews = true) }
        HomeBlock.HOT_TOPICS -> List(HOT_COUNT) { TopicCompactCardSkeleton(it, isNews = false) }
        HomeBlock.UPDATES -> List(UPDATES_COUNT) { AnimeUpdateSkeleton }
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
        HomeTile.CLUBS -> router.navigateTo(Screens.CLUBS)
        HomeTile.COLLECTIONS -> openTopics(ForumType.COLLECTIONS)
        HomeTile.CRITIQUES -> openTopics(ForumType.CRITIQUES)
        HomeTile.ARTICLES -> openTopics(ForumType.ARTICLES)
        HomeTile.CONTESTS -> router.navigateTo(Screens.CONTESTS)
        HomeTile.TIERLISTS -> router.navigateTo(Screens.TIERLISTS)
        HomeTile.USERS -> router.navigateTo(Screens.USER_SEARCH)
        HomeTile.RECOMMENDATIONS, HomeTile.TOP_ANIME -> onOpenWeb(tile.sitePath?.appendHostIfNeed())
    }

    /** The › of a block's title. */
    fun onBlockOpened(block: HomeBlock) = when (block) {
        HomeBlock.ONGOINGS -> onShortcutClicked(Type.ANIME, shortcutsProvider.ongoings)
        HomeBlock.ACTIVITY -> openMyHistory()
        HomeBlock.NEWS -> openTopics(ForumType.NEWS)
        HomeBlock.HOT_TOPICS -> openTopics(TopicListType.Hot)
        HomeBlock.UPDATES -> router.navigateTo(Screens.ANIME_UPDATES)
        HomeBlock.CONTENT -> openTopics(TopicListType.Content)
    }

    fun onSiteFormClicked() {
        ForumType.NEWS.siteForm?.let { openSiteForm(it, userInteractor, ::loadAnew) }
    }

    private fun openMyHistory() = userInteractor.getMyUserId()
            .subscribe({ router.navigateTo(Screens.USER_HISTORY, UserHistoryNavigationData(it, name = null)) }, this::showErrorText)
            .addToDisposables()

    override fun onTopicClicked(id: Long) {
        val topic = states.values
                .mapNotNull { (it as? BlockState.Loaded)?.block?.content as? HomeContent.Topics }
                .flatMap { it.items }
                .find { it.id == id }
        router.navigateTo(Screens.TOPIC_DETAILS, topic?.let { TopicNavigationData(it, topicConverter.marksOf(it)) } ?: TopicNavigationData(id))
    }

    private fun openTopics(forum: ForumType) = openTopics(TopicListType.Forum(forum))

    private fun openTopics(type: TopicListType) = router.navigateTo(Screens.TOPICS, type)

    private companion object {
        const val TAG = "HomePresenter"

        /** The blocks below «Каталог» wait for those above it, but not longer. */
        const val WAIT_SECONDS = 2L

        const val NEWS_COUNT = 4
        const val NEWS_SPARE = 4
        const val HOT_COUNT = 3
        const val UPDATES_COUNT = 3

        //without the contests, which are rare
        const val CONTENT_COUNT = 3
    }
}
