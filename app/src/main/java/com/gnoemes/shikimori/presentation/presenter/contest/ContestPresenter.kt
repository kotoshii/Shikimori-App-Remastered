package com.gnoemes.shikimori.presentation.presenter.contest

import android.util.Log
import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.domain.contest.ContestInteractor
import com.gnoemes.shikimori.domain.topic.TopicInteractor
import com.gnoemes.shikimori.entity.common.domain.NamedEntry
import com.gnoemes.shikimori.entity.common.domain.Screens
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText
import com.gnoemes.shikimori.entity.contest.domain.ContestDetails
import com.gnoemes.shikimori.entity.contest.domain.ContestNavigationData
import com.gnoemes.shikimori.entity.contest.domain.ContestState
import com.gnoemes.shikimori.entity.contest.presentation.ContestContent
import com.gnoemes.shikimori.entity.contest.presentation.ContestDiscussion
import com.gnoemes.shikimori.entity.contest.presentation.ContestHeadSkeletonRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestRoundPart
import com.gnoemes.shikimori.entity.contest.presentation.ContestRoundSkeletonRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestSitePage
import com.gnoemes.shikimori.entity.contest.presentation.ContestStandingsSkeletonRow
import com.gnoemes.shikimori.entity.contest.presentation.ContestTab
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicNavigationData
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.presenter.common.converter.HtmlContentParser
import com.gnoemes.shikimori.presentation.presenter.contest.converter.ContestPageConverter
import com.gnoemes.shikimori.presentation.view.contest.details.ContestView
import com.gnoemes.shikimori.utils.appendHostIfNeed
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.functions.BiFunction
import io.reactivex.schedulers.Schedulers
import org.joda.time.LocalDate
import javax.inject.Inject

/**
 * A contest. It comes with all of its rounds, but its members only as ids, so their names are a second request; the topic where
 * it is discussed is a third one, and the page opens without it too. The same for a guest and for a signed-in user.
 */
@InjectViewState
class ContestPresenter @Inject constructor(
        private val interactor: ContestInteractor,
        private val topicInteractor: TopicInteractor,
        private val parser: HtmlContentParser,
        private val converter: ContestPageConverter
) : BaseNetworkPresenter<ContestView>() {

    lateinit var data: ContestNavigationData

    //null until the page has loaded
    private var content: ContestContent? = null

    //null until it has loaded, and when the contest has none
    private var topic: Topic? = null

    private val pageLoad = loadSlot()
    private val topicLoad = loadSlot()

    private val siteUrl: String
        get() = "/contests/${data.id}".appendHostIfNeed()

    override val galleryName: String
        get() = content?.contest?.contest?.name.orEmpty()

    ///////////////////////////////////////////////////////////////////////////
    // LOADING
    ///////////////////////////////////////////////////////////////////////////

    /** The whole page from its skeleton: also «Повторить» on the error view. */
    override fun initData() {
        viewState.hideNetworkView()
        viewState.showContent(true)
        //from a link nothing is known of the contest
        viewState.showRows(listOf(ContestHeadSkeletonRow,
                if (data.hasResults) ContestStandingsSkeletonRow else ContestRoundSkeletonRow))
        load()
    }

    /** What is on screen stays until the answers come. */
    fun onRefresh() = load()

    private fun load() {
        topicLoad.cancel()
        pageLoad.start {
            if (content != null) viewState.onShowLoading()
            Single.zip(loadPage(), loadTopic(), BiFunction { page: LoadedPage, topic: TopicAnswer -> page to topic })
                    .subscribe({ (page, topic) -> onLoaded(page, topic) }, this::onFailed)
        }
    }

    private class LoadedPage(val contest: ContestDetails, val members: Map<Long, NamedEntry>, val description: RichText)

    private sealed class TopicAnswer {
        class Found(val topic: Topic) : TopicAnswer()
        object None : TopicAnswer()
        class Failed(val error: Throwable) : TopicAnswer()
    }

    private fun loadPage(): Single<LoadedPage> =
            interactor.getContest(data.id)
                    .flatMap { contest ->
                        interactor.getMembers(contest)
                                .observeOn(Schedulers.computation())
                                .map { LoadedPage(contest, it, readDescription(contest)) }
                    }
                    .observeOn(AndroidSchedulers.mainThread())

    //the api gives a draft's too, which the site does not show to the users
    private fun readDescription(contest: ContestDetails): RichText =
            parser.parse(contest.descriptionHtml.takeUnless { contest.contest.state == ContestState.CREATED }, siteUrl)

    private fun loadTopic(): Single<TopicAnswer> =
            topicInteractor.getContestTopic(data.id)
                    .map<TopicAnswer> { TopicAnswer.Found(it) }
                    .toSingle(TopicAnswer.None)
                    .onErrorReturn { TopicAnswer.Failed(it) }

    private fun onLoaded(page: LoadedPage, answer: TopicAnswer) {
        val old = content
        content = ContestContent(
                page.contest,
                page.description,
                page.members,
                discussion = readTopic(answer),
                tab = old?.tab?.takeIf { it in converter.tabsOf(page.contest) } ?: converter.firstTab(page.contest, data.round),
                part = old?.part ?: ContestRoundPart.MATCHES
        )
        viewState.onHideLoading()
        showPage()
    }

    private fun readTopic(answer: TopicAnswer): ContestDiscussion? {
        when (answer) {
            is TopicAnswer.Found -> topic = answer.topic
            is TopicAnswer.None -> topic = null
            //a refresh that failed in part leaves what was there
            is TopicAnswer.Failed -> {
                Log.e(TAG, "the topic of contest ${data.id} did not load", answer.error)
                if (topic == null) return ContestDiscussion.Failed
            }
        }
        return topic?.let { ContestDiscussion.Loaded(it.commentsCount) }
    }

    private fun onFailed(throwable: Throwable) {
        Log.e(TAG, "contest ${data.id} did not load", throwable)
        viewState.onHideLoading()
        val message = errorMessage(throwable)
        if (content != null) {
            //the refresh has ended the load of the topic
            changeDiscussion { if (it == ContestDiscussion.Loading) ContestDiscussion.Failed else it }
            if (message != null) viewState.showErrorMessage(message) else viewState.showFailure(R.string.contest_refresh_failed)
        } else {
            //also for an answer that could not be read, which has no message
            viewState.showContent(false)
            viewState.showNetworkView()
            message?.let(viewState::showErrorMessage)
        }
    }

    private fun showPage() {
        content?.let { viewState.showRows(converter.convert(it, LocalDate.now())) }
    }

    private fun changeDiscussion(change: (ContestDiscussion?) -> ContestDiscussion?) {
        content = content?.let { it.copy(discussion = change(it.discussion)) }
        showPage()
    }

    ///////////////////////////////////////////////////////////////////////////
    // UI ACTIONS
    ///////////////////////////////////////////////////////////////////////////

    /** A round opens on its matches. */
    fun onTabChosen(tab: ContestTab) {
        if (tab == content?.tab) return
        content = content?.copy(tab = tab, part = ContestRoundPart.MATCHES)
        showPage()
    }

    /** «Матчи» or «Рейтинг» of a finished round. */
    fun onPartChosen(part: ContestRoundPart) {
        content = content?.copy(part = part)
        showPage()
    }

    /** Opens the topic; one that did not load with the page is loaded first. */
    fun onDiscussionClicked() {
        if (topic != null) openTopic()
        else if (content?.discussion == ContestDiscussion.Failed) topicLoad.start {
            changeDiscussion { ContestDiscussion.Loading }
            loadTopic().subscribe { answer ->
                changeDiscussion { readTopic(answer) }
                if (topic != null) openTopic()
                else if (answer is TopicAnswer.Failed) viewState.showFailure(R.string.contest_discussion_failed)
            }
        }
    }

    //the api calls it only «Обсуждение турнира»
    private fun openTopic() {
        val named = topic?.copy(title = content?.contest?.contest?.name.orEmpty()) ?: return
        router.navigateTo(Screens.TOPIC_DETAILS, TopicNavigationData(named, marks = null))
    }

    fun onSitePageClicked(page: ContestSitePage) = onOpenWeb(when (page) {
        ContestSitePage.GRID -> "$siteUrl/grid"
        ContestSitePage.CANDIDATES -> siteUrl
    })

    /** The round that is voted on now, on the site. */
    fun onVoteClicked() {
        content?.contest?.currentRound?.let { onOpenWeb("$siteUrl/rounds/${it.key}") }
    }

    fun onOpenSite() = onOpenWeb(siteUrl)

    fun onShare() = router.navigateTo(Screens.SHARE, siteUrl)

    private companion object {
        const val TAG = "Contest"
    }
}
