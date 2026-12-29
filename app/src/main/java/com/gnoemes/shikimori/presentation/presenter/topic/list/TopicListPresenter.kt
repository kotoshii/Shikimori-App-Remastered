package com.gnoemes.shikimori.presentation.presenter.topic.list

import android.util.Log
import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.draft.TopicDraftStore
import com.gnoemes.shikimori.data.local.topic.WrittenTopics
import com.gnoemes.shikimori.domain.tierlist.TierlistInteractor
import com.gnoemes.shikimori.domain.topic.ContentTopicsInteractor
import com.gnoemes.shikimori.domain.topic.TopicInteractor
import com.gnoemes.shikimori.domain.user.UserInteractor
import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.Screens
import com.gnoemes.shikimori.entity.common.presentation.SkeletonItem
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistNavigationData
import com.gnoemes.shikimori.entity.topic.domain.TierlistCard
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicListType
import com.gnoemes.shikimori.entity.topic.domain.TopicNavigationData
import com.gnoemes.shikimori.entity.topic.presentation.NewTopicRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardSkeleton
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicSiteFormRow
import com.gnoemes.shikimori.entity.topic.presentation.openingContests
import com.gnoemes.shikimori.presentation.presenter.base.BasePaginationPresenter
import com.gnoemes.shikimori.presentation.presenter.topic.converter.TopicViewModelConverter
import com.gnoemes.shikimori.presentation.presenter.topic.provider.TopicResourceProvider
import com.gnoemes.shikimori.presentation.view.topic.list.TopicListView
import com.gnoemes.shikimori.utils.NEW_TOPIC_SECTIONS
import com.gnoemes.shikimori.utils.siteForm
import com.gnoemes.shikimori.utils.siteUrl
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.functions.BiFunction
import io.reactivex.schedulers.Schedulers
import javax.inject.Inject

@InjectViewState
class TopicListPresenter @Inject constructor(
        private val interactor: TopicInteractor,
        private val contentInteractor: ContentTopicsInteractor,
        private val tierlistInteractor: TierlistInteractor,
        private val userInteractor: UserInteractor,
        private val writtenTopics: WrittenTopics,
        private val drafts: TopicDraftStore,
        private val converter: TopicViewModelConverter,
        private val topicResourceProvider: TopicResourceProvider
) : BasePaginationPresenter<TopicCardViewModel, TopicListView>() {

    lateinit var type: TopicListType

    /** Null for a list that is no forum: a block of the homepage, or a part of a club's page. */
    private val forum: ForumType?
        get() = (type as? TopicListType.Forum)?.type

    //whether the list on screen was loaded for a guest; null before the first load
    private var loadedForGuest: Boolean? = null

    //the user's own topics here since the app was opened, as the list on screen was loaded
    private var loadedWritten = 0
    private val written: Int
        get() = forum?.let(writtenTopics::count) ?: 0

    //the tierlists of every page read so far, by their topics' ids; null in every other list. Without the site's own login
    //its list has no 18+ ones, which the api's list for a signed-in user has, and then the rest stand further down here
    //than there
    private var tierlistCards: Map<Long, TierlistCard>? = null
    private var haveTierlistNamesFailed = false

    //the 18+ tierlists of the pages on screen: the site names them only to a user signed in there
    private var hasCensoredTierlists = false
    private var hasCensoredNames = false
    private var isSiteLoginClosed = false
    private var isSigningInOnSite = false

    //what the cards open: the topics' own pages, by their ids
    private val topicPages = HashMap<Long, TopicNavigationData>()

    //what a card of «Тирлисты» opens, by the ids of the topics
    private val tierlistPages = HashMap<Long, TierlistNavigationData>()

    private val isGuest: Boolean
        get() = !userInteractor.isSignedIn()

    /** Nearly every news has a picture, so its skeleton has one too. */
    val hasPictures: Boolean
        get() = forum == ForumType.NEWS

    /** A block of the homepage has no page of its own on the site. */
    val hasSitePage: Boolean
        get() = type.siteUrl != null

    /** Whose topics they are, under the list's name; null for a list of no club. */
    val clubName: String?
        get() = (type as? TopicListType.OfClub)?.clubName

    /** A critique or an article comes with its whole text, about 200 KB each: fewer of them at a time. */
    private val pageSize: Int
        get() = when (forum) {
            ForumType.CRITIQUES -> 5
            ForumType.ARTICLES -> 10
            //as many as the site has on a page
            ForumType.TIERLISTS -> 8
            else -> Constants.DEFAULT_LIMIT
        }

    override val firstLoadRows: List<SkeletonItem>
        get() = List(FIRST_LOAD_CARDS) { TopicCardSkeleton(it, hasPictures) }

    //a section, or the list of them all
    private val isForNewTopics: Boolean
        get() = forum == ForumType.ALL || forum in NEW_TOPIC_SECTIONS

    /** The app's own form, or the site's for the other kinds. Both let only a signed-in user fill them in. */
    override val headerRows: List<Any>
        get() = if (isGuest) emptyList()
        else listOfNotNull(forum?.siteForm?.let { TopicSiteFormRow(it.name) }, NewTopicRow(isStarted = drafts.has()).takeIf { isForNewTopics })

    override fun initData() {
        super.initData()

        viewState.setTitle(topicResourceProvider.getListName(type))

        if (forum == ForumType.MY_CLUBS) viewState.setEmptyText(R.string.forum_my_clubs_empty)
        if (type is TopicListType.Hot) viewState.setEmptyText(R.string.topic_hot_empty)
    }

    override fun loadData() {
        loadedForGuest = isGuest
        loadedWritten = written
        if (isGuest) showSiteLogin()
        super.loadData()
    }

    //the user signed in or out meanwhile: the site's form is for a signed-in user, and so is the site's 18+ setting,
    //which decides the topics the api sends. Or the user is back from a topic of their own, which the list lacks
    override fun onViewReattached() {
        val wasSigningIn = isSigningInOnSite
        isSigningInOnSite = false
        if (loadedForGuest != null && (loadedForGuest != isGuest || wasSigningIn || loadedWritten != written)) loadAnew()
        //back from the form, the button can have another word
        else showHeaderAnew()
    }

    //the cards' previews are read from the topics' HTML, which takes a while on a long post: off the main thread
    override fun getPaginatorRequestFactory(): (Int) -> Single<Page<TopicCardViewModel>> {
        return { page: Int ->
            getTopics(page)
                    .observeOn(Schedulers.computation())
                    .map { page ->
                        val cards = page.map { topics ->
                            //the club is named over the list, not again on each card
                            val cards = if (type is TopicListType.ClubTopics) converter.convertClubTopics(topics)
                            else converter.convertCards(topics, withForum = forum == ForumType.ALL || type is TopicListType.Hot, tierlistCards)
                            if (type is TopicListType.Content) cards.openingContests(topics) else cards
                        }
                        LoadedPage(
                                cards,
                                page.items.zip(cards.items).associate { (topic, card) -> topic.id to TopicNavigationData(topic, card.marks) },
                                getTierlistPages(page.items, cards.items)
                        )
                    }
                    .observeOn(AndroidSchedulers.mainThread())
                    .doOnSuccess {
                        topicPages += it.topicPages
                        tierlistPages += it.tierlistPages
                        checkSiteLogin(page, it.cards.items)
                        if (interactor.takeIgnoredFailure()) viewState.showErrorMessage(topicResourceProvider.ignoredTopicsFailed)
                    }
                    .map { it.cards }
        }
    }

    /** A page's cards, and what a tap on each opens. */
    private class LoadedPage(
            val cards: Page<TopicCardViewModel>,
            val topicPages: Map<Long, TopicNavigationData>,
            val tierlistPages: Map<Long, TierlistNavigationData>
    )

    private fun getTopics(page: Int): Single<Page<Topic>> = when (val type = type) {
        is TopicListType.Forum ->
            if (type.type == ForumType.TIERLISTS) getTierlists(page) else interactor.getList(type.type, page, pageSize)
        is TopicListType.Hot -> wholeList(page) { interactor.getHotTopics() }
        is TopicListType.Content -> wholeList(page) { contentInteractor.getAll() }
        is TopicListType.ClubTopics -> interactor.getClubTopics(type.clubId, page, pageSize)
        is TopicListType.ClubCollections -> interactor.getClubCollections(type.clubId, page)
    }

    /**
     * The api's topics lack the tierlists' names and votes, so the same page of the site's own list is read next to them.
     * When only that one fails, the list opens all the same, without them.
     */
    private fun getTierlists(page: Int): Single<Page<Topic>> = Single.zip(
            interactor.getList(ForumType.TIERLISTS, page, pageSize),
            tierlistInteractor.getCards(page)
                    .doOnError { Log.e("Tierlists", "the names on page $page: $it") }
                    .onErrorReturnItem(emptyMap()),
            BiFunction { topics, cards -> topics.also { addTierlistCards(page, it.items, cards) } }
    )

    private fun addTierlistCards(page: Int, topics: List<Topic>, cards: Map<Long, TierlistCard>) {
        val allCards = tierlistCards.orEmpty() + cards
        tierlistCards = allCards

        val haveFailed = cards.isEmpty() && topics.any { it.id !in allCards }
        //once, not again with every page of the list
        if (haveFailed && (page == 1 || !haveTierlistNamesFailed)) viewState.showErrorMessage(topicResourceProvider.tierlistNamesFailed)
        haveTierlistNamesFailed = haveFailed
    }

    /**
     * The user is signed in to the app, and the site has answered, but has named none of the 18+ tierlists: it no longer knows
     * the user's login there. All of them, not one: a topic can move to another page between the two requests.
     */
    private fun checkSiteLogin(page: Int, cards: List<TopicCardViewModel>) {
        if (forum != ForumType.TIERLISTS) return
        if (page == 1) {
            hasCensoredTierlists = false
            hasCensoredNames = false
        }
        if (!haveTierlistNamesFailed) {
            val censored = cards.filter { it.isCensored }
            hasCensoredTierlists = hasCensoredTierlists || censored.isNotEmpty()
            hasCensoredNames = hasCensoredNames || censored.any { it.id in tierlistCards.orEmpty() }
        }
        showSiteLogin()
    }

    private fun showSiteLogin() =
            viewState.showSiteLogin(!isGuest && hasCensoredTierlists && !hasCensoredNames && !isSiteLoginClosed)

    fun onSiteLoginClosed() {
        isSiteLoginClosed = true
        showSiteLogin()
    }

    override fun onSiteSignIn() {
        isSigningInOnSite = true
        super.onSiteSignIn()
    }

    private fun getTierlistPages(topics: List<Topic>, cards: List<TopicCardViewModel>): Map<Long, TierlistNavigationData> {
        if (forum != ForumType.TIERLISTS) return emptyMap()
        return topics.zip(cards).mapNotNull { (topic, card) ->
            topic.linkedId?.let { topic.id to TierlistNavigationData(it, topic.user.id, card.isCensored) }
        }.toMap()
    }

    //the tierlist itself, which has a way to its topic; other lists open the topic
    override fun onTopicClicked(id: Long) {
        val tierlist = tierlistPages[id]
        if (tierlist != null) router.navigateTo(Screens.TIERLIST, tierlist)
        else router.navigateTo(Screens.TOPIC_DETAILS, topicPages[id] ?: TopicNavigationData(id))
    }

    //the list comes whole, so its first page is the last one too. The paginator can still ask for the second: after a
    //refresh that failed it no longer knows that the list has ended
    private fun wholeList(page: Int, load: () -> Single<List<Topic>>): Single<Page<Topic>> =
            if (page > 1) Single.just(Page(emptyList(), isLast = true))
            else load().map { Page(it, isLast = true) }

    fun onOpenSite() = onOpenWeb(type.siteUrl)

    //a list open to all sections picks none
    fun onNewTopicClicked() = router.navigateTo(Screens.NEW_TOPIC, forum.takeIf { it in NEW_TOPIC_SECTIONS })

    fun onSiteFormClicked() {
        forum?.siteForm?.let { openSiteForm(it, userInteractor, ::loadAnew) }
    }

    private companion object {
        const val FIRST_LOAD_CARDS = 5
    }
}
