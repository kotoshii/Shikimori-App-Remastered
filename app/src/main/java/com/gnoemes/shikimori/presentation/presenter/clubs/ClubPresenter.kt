package com.gnoemes.shikimori.presentation.presenter.clubs

import android.util.Log
import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.topic.WrittenTopics
import com.gnoemes.shikimori.domain.club.ClubInteractor
import com.gnoemes.shikimori.domain.comment.CommentInteractor
import com.gnoemes.shikimori.domain.topic.TopicInteractor
import com.gnoemes.shikimori.domain.user.UserInteractor
import com.gnoemes.shikimori.entity.anime.domain.ScreenshotsNavigationData
import com.gnoemes.shikimori.entity.app.domain.exceptions.ServiceCodeException
import com.gnoemes.shikimori.entity.auth.AuthType
import com.gnoemes.shikimori.entity.club.domain.ClubBroadcastNavigationData
import com.gnoemes.shikimori.entity.club.domain.ClubDetails
import com.gnoemes.shikimori.entity.club.domain.ClubListNavigationData
import com.gnoemes.shikimori.entity.club.domain.ClubPart
import com.gnoemes.shikimori.entity.club.domain.ClubPolicy
import com.gnoemes.shikimori.entity.club.domain.ClubRole
import com.gnoemes.shikimori.entity.club.presentation.ClubAvatarsSkeletonRow
import com.gnoemes.shikimori.entity.club.presentation.ClubHeadRow
import com.gnoemes.shikimori.entity.club.presentation.ClubHeadSkeletonRow
import com.gnoemes.shikimori.entity.club.presentation.ClubNoDescriptionRow
import com.gnoemes.shikimori.entity.club.presentation.ClubPartContent
import com.gnoemes.shikimori.entity.club.presentation.ClubPicturesSkeletonRow
import com.gnoemes.shikimori.entity.club.presentation.ClubPostersSkeletonRow
import com.gnoemes.shikimori.entity.club.presentation.ClubTile
import com.gnoemes.shikimori.entity.club.presentation.ClubTitleSkeletonRow
import com.gnoemes.shikimori.entity.club.presentation.UserClubViewModel
import com.gnoemes.shikimori.entity.comment.domain.CommentableType
import com.gnoemes.shikimori.entity.common.domain.Screens
import com.gnoemes.shikimori.entity.common.presentation.BlockErrorRow
import com.gnoemes.shikimori.entity.common.presentation.BlockHeaderRow
import com.gnoemes.shikimori.entity.common.presentation.DescriptionRow
import com.gnoemes.shikimori.entity.common.presentation.ListDividerItem
import com.gnoemes.shikimori.entity.common.presentation.SiteSectionRow
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicListType
import com.gnoemes.shikimori.entity.topic.domain.TopicNavigationData
import com.gnoemes.shikimori.entity.topic.presentation.CommentSkeletonRow
import com.gnoemes.shikimori.entity.topic.presentation.TopicCompactCardSkeleton
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.presenter.clubs.converter.ClubPageConverter
import com.gnoemes.shikimori.presentation.presenter.common.converter.HtmlContentParser
import com.gnoemes.shikimori.presentation.view.clubs.details.ClubView
import com.gnoemes.shikimori.utils.appendHostIfNeed
import com.gnoemes.shikimori.utils.errorRes
import com.gnoemes.shikimori.utils.nameRes
import com.gnoemes.shikimori.utils.siteForm
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import java.net.HttpURLConnection
import javax.inject.Inject

/**
 * A club, sent to the view whole, as one list of rows. The club's own answer has its top, its description and most of its parts;
 * the other parts ([LOADED_APART]) load side by side with it, each with its skeleton, or with «Повторить» in its place.
 */
@InjectViewState
class ClubPresenter @Inject constructor(
        private val interactor: ClubInteractor,
        private val topicInteractor: TopicInteractor,
        private val commentInteractor: CommentInteractor,
        private val userInteractor: UserInteractor,
        private val writtenTopics: WrittenTopics,
        private val parser: HtmlContentParser,
        private val converter: ClubPageConverter
) : BaseNetworkPresenter<ClubView>() {

    var id: Long = 0

    private class LoadedClub(
            val details: ClubDetails,
            val club: UserClubViewModel,
            val description: RichText,
            val parts: Map<ClubPart, ClubPartContent>
    )

    private sealed class PartState {
        object Loading : PartState()
        object Failed : PartState()
        class Loaded(val content: ClubPartContent) : PartState()
    }

    //null until it has loaded
    private var loaded: LoadedClub? = null

    //of those that load apart
    private val states = mutableMapOf<ClubPart, PartState>()

    private val clubLoad = loadSlot()
    private val partLoads = LOADED_APART.associateWith { loadSlot() }
    private val ownTopicLoad = loadSlot()

    private var isClubLoading = false
    private val running = mutableSetOf<ClubPart>()

    //the topic where the club is discussed, and whether it is as new as the page
    private var ownTopic: Topic? = null
    private var isOwnTopicNew = false

    //its number comes with the club or with the club's topics, whichever is here first
    private val topicId: Long?
        get() = loaded?.details?.topicId ?: ownTopic?.id

    //the comments are that topic's, so they wait for its number
    private var areCommentsWaiting = false

    //how often that topic was changed, now and when they were asked for (WrittenTopics)
    private val topicChanges: Int
        get() = topicId?.let(writtenTopics::changes) ?: 0
    private var loadedChanges = 0

    //the user asked for the page again: the circle is on until every load has ended
    private var isRefreshing = false
    private var refreshError: Throwable? = null

    //the signed-in user the page was loaded for; null for a guest
    private var loadedFor: Long? = null

    private val siteUrl: String
        get() = "/clubs/$id".appendHostIfNeed()

    override val galleryName: String
        get() = loaded?.club?.name.orEmpty()

    ///////////////////////////////////////////////////////////////////////////
    // LOADING
    ///////////////////////////////////////////////////////////////////////////

    /** The whole page from its skeleton: also «Повторить» on the error view, and for another user. */
    override fun initData() {
        loadedFor = userInteractor.getSignedInUserId()
        clear()
        viewState.hideNetworkView()
        viewState.showContent(true)
        load()
    }

    override fun onViewReattached() {
        if (loadedFor != userInteractor.getSignedInUserId()) initData()
        else if (loadedChanges != topicChanges) reloadComments()
    }

    //the user is back from «Рассылка», which is a comment in the club's topic
    private fun reloadComments() {
        loadPart(ClubPart.COMMENTS, isRetry = true)
        isOwnTopicNew = false
        loadOwnTopic()
    }

    /** What is on screen stays until the answers come. */
    fun onRefresh() {
        if (loadedFor != userInteractor.getSignedInUserId()) {
            initData()
            return
        }
        isRefreshing = true
        viewState.onShowLoading()
        load()
    }

    private fun clear() {
        clubLoad.cancel()
        partLoads.values.forEach { it.cancel() }
        ownTopicLoad.cancel()
        isClubLoading = false
        running.clear()
        areCommentsWaiting = false
        loaded = null
        ownTopic = null
        LOADED_APART.forEach { states[it] = PartState.Loading }
        isRefreshing = false
        viewState.onHideLoading()
    }

    private fun load() {
        refreshError = null
        isOwnTopicNew = false
        ownTopicLoad.cancel()
        isClubLoading = true
        running += LOADED_APART

        clubLoad.start {
            interactor.getClub(id)
                    .observeOn(Schedulers.computation())
                    .map { LoadedClub(it, converter.convertClub(it.club), parser.parse(it.descriptionHtml, siteUrl), converter.convertParts(it)) }
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(this::onClubLoaded, this::onClubFailed)
        }
        LOADED_APART.forEach { loadPart(it) }
        showPage()
    }

    private fun loadPart(part: ClubPart, isRetry: Boolean = false) {
        if (states[part] !is PartState.Loaded) states[part] = PartState.Loading
        running += part
        if (part == ClubPart.COMMENTS) {
            loadedChanges = topicChanges
            areCommentsWaiting = topicId == null
            if (areCommentsWaiting) return
        }
        partLoads.getValue(part).start {
            getContent(part)
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe({ onPartLoaded(part, it) }, { onPartFailed(part, it, isRetry) })
        }
    }

    private fun getContent(part: ClubPart): Single<ClubPartContent> = when (part) {
        ClubPart.TOPICS -> topicInteractor.getFirstClubTopics(id, TOPICS)
                .doOnSuccess { it.own?.let(::onOwnTopicLoaded) }
                .observeOn(Schedulers.computation())
                .map { converter.convertTopics(it.others) }
        ClubPart.COLLECTIONS -> topicInteractor.getFirstClubCollections(id)
                .observeOn(Schedulers.computation())
                .map(converter::convertCollections)
        ClubPart.COMMENTS -> commentInteractor.getList(checkNotNull(topicId), CommentableType.TOPIC, page = 1, limit = COMMENTS)
                .observeOn(Schedulers.computation())
                .map { converter.convertComments(it.items) }
        ClubPart.RANOBE -> interactor.getFirstRanobe(id).map(converter::convertRanobe)
        ClubPart.CLUBS -> interactor.getFirstLinkedClubs(id).map(converter::convertLinkedClubs)
        else -> error("$part comes with the club")
    }

    private fun loadWaitingComments() {
        if (!areCommentsWaiting) return
        if (topicId != null) loadPart(ClubPart.COMMENTS)
        else if (loaded != null) {
            //a club without a topic of its own
            areCommentsWaiting = false
            onPartLoaded(ClubPart.COMMENTS, converter.convertComments(emptyList()))
        }
    }

    private fun onClubLoaded(club: LoadedClub) {
        loaded = club
        isClubLoading = false
        loadWaitingComments()
        onEnded()
    }

    private fun onClubFailed(throwable: Throwable) {
        Log.e(TAG, "club $id did not load", throwable)
        val isGone = (throwable as? ServiceCodeException)?.serviceCode == HttpURLConnection.HTTP_NOT_FOUND
        if (loaded != null && !isGone) {
            refreshError = throwable
            isClubLoading = false
            onEnded()
            return
        }

        clear()
        viewState.showContent(false)
        if (isGone) viewState.showUnavailable(isGuest = loadedFor == null)
        else {
            //also for an answer that could not be read, which has no message
            viewState.showNetworkView()
            errorMessage(throwable)?.let(viewState::showErrorMessage)
        }
    }

    private fun onPartLoaded(part: ClubPart, content: ClubPartContent) {
        states[part] = PartState.Loaded(content)
        if (topicInteractor.takeIgnoredFailure()) viewState.showIgnoredTopicsFailed()
        onPartEnded(part)
    }

    private fun onPartFailed(part: ClubPart, throwable: Throwable, isRetry: Boolean) {
        Log.e(TAG, "$part of club $id did not load", throwable)
        if (states[part] !is PartState.Loaded) states[part] = PartState.Failed
        //with no network it fails at once and the same line stays: without a message the tap looks as if it did nothing
        if (isRetry && !isRefreshing) showErrorText(throwable)
        refreshError = throwable
        onPartEnded(part)
    }

    private fun onPartEnded(part: ClubPart) {
        running -= part
        onEnded()
    }

    private fun onEnded() {
        loadOwnTopic()
        showPage()
        if (!isRefreshing || isClubLoading || running.isNotEmpty()) return

        isRefreshing = false
        viewState.onHideLoading()
        refreshError?.let { error ->
            val message = errorMessage(error)
            if (message != null) viewState.showErrorMessage(message) else viewState.showRefreshFailed()
        }
    }

    /** The topic where the club is discussed, when it is not among the club's latest ones. Without it there is no number of comments. */
    private fun loadOwnTopic() {
        val topicId = loaded?.details?.topicId ?: return
        if (isOwnTopicNew || isClubLoading || ClubPart.TOPICS in running) return
        //once for each load of the page
        isOwnTopicNew = true
        ownTopicLoad.start {
            topicInteractor.getDetails(topicId).subscribe({
                onOwnTopicLoaded(it)
                showPage()
            }, { Log.w(TAG, "the topic of club $id did not load", it) })
        }
    }

    private fun onOwnTopicLoaded(topic: Topic) {
        ownTopic = topic
        isOwnTopicNew = true
        loadWaitingComments()
    }

    fun onRetryPart(part: ClubPart) {
        loadPart(part, isRetry = true)
        showPage()
    }

    ///////////////////////////////////////////////////////////////////////////
    // ROWS
    ///////////////////////////////////////////////////////////////////////////

    private fun showPage() = viewState.showRows(topRows() + ClubPart.values().flatMap(::partRows))

    private fun topRows(): List<Any> {
        val loaded = loaded ?: return listOf(ClubHeadSkeletonRow(hasTiles = loadedFor != null))
        return listOf(
                ClubHeadRow(loaded.club, loaded.details.members.total ?: 0, topicId != null, ownTopic?.commentsCount, tiles(loaded.details)),
                //a description can start with a picture, which looked like a part of the top
                ListDividerItem,
                if (loaded.description.isEmpty) ClubNoDescriptionRow else DescriptionRow(loaded.description)
        )
    }

    //as the site has its buttons: none for a guest, and none to join for one who needs an invitation
    private fun tiles(details: ClubDetails): List<ClubTile> {
        if (loadedFor == null) return emptyList()
        if (details.role == null) return listOfNotNull(ClubTile.JOIN.takeIf { details.club.policyJoin == ClubPolicy.FREE })
        //the api does not name the club's owner: its topic is the owner's
        val isOwner = ownTopic?.user?.id == loadedFor
        return listOfNotNull(
                ClubTile.LEAVE,
                ClubTile.INVITE.takeIf { details.canInvite(isOwner) },
                ClubTile.CREATE_TOPIC,
                ClubTile.BROADCAST.takeIf { details.role == ClubRole.ADMIN && topicId != null }
        )
    }

    private fun partRows(part: ClubPart): List<Any> {
        val loaded = loaded
        if (part == ClubPart.PAGES) {
            return if (loaded == null) emptyList() else listOf(BlockHeaderRow<ClubPart>(part.nameRes), SiteSectionRow(R.string.club_pages_text))
        }
        if (part !in LOADED_APART) return loaded?.let { contentRows(part, it.parts.getValue(part)) } ?: skeletons(part)

        return when (val state = states.getValue(part)) {
            is PartState.Loaded -> contentRows(part, state.content)
            is PartState.Loading -> skeletons(part)
            //the club can fail too, and the error view takes the page then: not a «Повторить» that goes away at once
            is PartState.Failed -> if (loaded == null) skeletons(part) else failedRows(part)
        }
    }

    private fun contentRows(part: ClubPart, content: ClubPartContent): List<Any> {
        if (content.rows.isEmpty()) return emptyList()
        //the full list has the club's name too, so a part that is here before the club does not open it yet
        val opens = part.takeIf { loaded != null }
        val total = if (part == ClubPart.COMMENTS) ownTopic?.commentsCount?.toInt() else content.total
        return listOf(BlockHeaderRow(part.nameRes, opens, count = total)) + content.rows
    }

    private fun failedRows(part: ClubPart): List<Any> =
            listOf(BlockHeaderRow<ClubPart>(part.nameRes), BlockErrorRow(part, checkNotNull(part.errorRes)))

    private fun skeletons(part: ClubPart): List<Any> {
        //many clubs have none of the others: they get a skeleton only when the rest of the page is there already
        if (loaded == null && part !in FIRST_SKELETONS) return emptyList()
        return listOf<Any>(ClubTitleSkeletonRow) + when (part) {
            ClubPart.TOPICS -> List(TOPICS) { TopicCompactCardSkeleton(it, isNews = true) }
            ClubPart.COLLECTIONS -> listOf(TopicCompactCardSkeleton(0, isNews = true))
            ClubPart.PICTURES -> listOf(ClubPicturesSkeletonRow)
            ClubPart.COMMENTS -> List(COMMENTS) { CommentSkeletonRow }
            ClubPart.MEMBERS, ClubPart.CLUBS -> listOf(ClubAvatarsSkeletonRow)
            else -> listOf(ClubPostersSkeletonRow)
        }
    }

    ///////////////////////////////////////////////////////////////////////////
    // TAPS
    ///////////////////////////////////////////////////////////////////////////

    /** The part in full. */
    fun onPartClicked(part: ClubPart) {
        val name = loaded?.club?.name ?: return
        when (part) {
            ClubPart.TOPICS -> router.navigateTo(Screens.TOPICS, TopicListType.ClubTopics(id, name))
            ClubPart.COLLECTIONS -> router.navigateTo(Screens.TOPICS, TopicListType.ClubCollections(id, name))
            ClubPart.COMMENTS -> onDiscussionClicked()
            else -> router.navigateTo(Screens.CLUB_LIST, ClubListNavigationData(id, name, part))
        }
    }

    /** The topic where the club is discussed. */
    fun onDiscussionClicked() {
        val page = ownTopic?.let(converter::pageOf) ?: topicId?.let { TopicNavigationData(it) } ?: return
        router.navigateTo(Screens.TOPIC_DETAILS, page)
    }

    override fun onTopicClicked(id: Long) {
        val known = states.values.mapNotNull { (it as? PartState.Loaded)?.content?.topics?.get(id) }.firstOrNull()
        router.navigateTo(Screens.TOPIC_DETAILS, known ?: TopicNavigationData(id))
    }

    fun onPictureClicked(index: Int) {
        val pictures = loaded?.details?.pictures?.items ?: return
        router.navigateTo(Screens.SCREENSHOTS, ScreenshotsNavigationData(index, pictures, galleryName))
    }

    fun onTileClicked(tile: ClubTile) {
        if (tile == ClubTile.BROADCAST) openBroadcast()
        else openSiteForm(tile.siteForm(id, isAdmin = loaded?.details?.role == ClubRole.ADMIN), userInteractor, ::initData)
    }

    private fun openBroadcast() {
        val name = loaded?.club?.name ?: return
        topicId?.let { router.navigateTo(Screens.CLUB_BROADCAST, ClubBroadcastNavigationData(it, name)) }
    }

    fun onOpenSite() = onOpenWeb(siteUrl)

    fun onShare() = router.navigateTo(Screens.SHARE, siteUrl)

    fun onSignIn() = router.navigateTo(Screens.AUTHORIZATION, AuthType.SIGN_IN)

    private companion object {
        const val TAG = "Club"

        const val TOPICS = 4
        const val COMMENTS = 3

        /** The parts that the club's own answer does not have, in the order of their requests. */
        val LOADED_APART = listOf(ClubPart.TOPICS, ClubPart.COMMENTS, ClubPart.RANOBE, ClubPart.CLUBS, ClubPart.COLLECTIONS)

        val FIRST_SKELETONS = setOf(ClubPart.TOPICS, ClubPart.PICTURES, ClubPart.COMMENTS, ClubPart.ANIME, ClubPart.MANGA, ClubPart.MEMBERS)
    }
}
