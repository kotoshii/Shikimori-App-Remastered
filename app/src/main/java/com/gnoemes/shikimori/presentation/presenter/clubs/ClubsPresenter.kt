package com.gnoemes.shikimori.presentation.presenter.clubs

import android.util.Log
import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.domain.club.ClubInteractor
import com.gnoemes.shikimori.domain.user.UserInteractor
import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.club.presentation.ClubNumbersState
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.SearchConstants
import com.gnoemes.shikimori.entity.common.presentation.BlockErrorRow
import com.gnoemes.shikimori.entity.common.presentation.SkeletonItem
import com.gnoemes.shikimori.entity.common.presentation.UserRowSkeleton
import com.gnoemes.shikimori.entity.topic.presentation.TopicSiteFormRow
import com.gnoemes.shikimori.presentation.presenter.base.BaseSearchListPresenter
import com.gnoemes.shikimori.presentation.presenter.clubs.converter.UserClubViewModelConverter
import com.gnoemes.shikimori.presentation.presenter.common.SiteLoginCheck
import com.gnoemes.shikimori.presentation.view.clubs.ClubsView
import com.gnoemes.shikimori.utils.SiteForm
import com.gnoemes.shikimori.utils.grouped
import io.reactivex.Single
import javax.inject.Inject

/**
 * «Клубы»: every club, the latest talked about first, with a search by name. The numbers of a club and its owner come from the
 * site's own list ([ClubNumbersReader]). A user's own clubs: `UserClubsPresenter`.
 */
@InjectViewState
class ClubsPresenter @Inject constructor(
        private val interactor: ClubInteractor,
        private val userInteractor: UserInteractor,
        private val converter: UserClubViewModelConverter
) : BaseSearchListPresenter<Club, ClubsView>() {

    //whether the list on screen was loaded for a guest, who gets no 18+ and no private clubs; null before the first load
    private var loadedForGuest: Boolean? = null

    //the clubs on screen
    private var clubs: List<Club> = emptyList()

    //the numbers of the clubs on screen, and those of a list that is loading in their place
    private var numbers: ClubNumbersReader? = null
    private var comingNumbers: ClubNumbersReader? = null

    //the 18+ and the private clubs have no numbers once the site does not know the user; back, it gives them again
    private val siteLogin = SiteLoginCheck(loadSlot(), userInteractor, { viewState.showSiteLogin(it) }, ::onSiteLoginRead)

    private val isGuest: Boolean
        get() = !userInteractor.isSignedIn()

    private val query: String?
        get() = typedSearch.query?.trim()

    override val firstLoadRows: List<SkeletonItem> = List(FIRST_LOAD_ROWS) { UserRowSkeleton }

    /** The site lets only a signed-in user fill in its form. A search has nothing to do with a new club. */
    override val headerRows: List<Any>
        get() = if (isGuest || query != null) emptyList() else listOf(TopicSiteFormRow(NEW_CLUB_FORM.name))

    override fun rowsOf(data: List<Club>): List<Any> {
        val rows = converter.apply(data)
        val numbers = numbers ?: return rows
        val awaited = numbers.awaited
        val withNumbers = rows.map { it.copy(numbers = numbersState(numbers, it.id in awaited, it.id)) }
        if (!numbers.hasFailed) return withNumbers

        val firstWithout = rows.indexOfFirst { it.id in awaited }
        if (firstWithout < 0) return withNumbers
        return withNumbers.take(firstWithout) + BlockErrorRow(Unit, R.string.club_numbers_failed) + withNumbers.drop(firstWithout)
    }

    private fun numbersState(reader: ClubNumbersReader, isAwaited: Boolean, club: Long): ClubNumbersState? {
        val numbers = reader[club]
        return when {
            numbers != null -> ClubNumbersState.Loaded(numbers.members.grouped(), numbers.comments?.grouped(), numbers.owner, numbers.ownerAvatar)
            isAwaited && !reader.hasFailed -> ClubNumbersState.Loading
            else -> null
        }
    }

    ///////////////////////////////////////////////////////////////////////////
    // LOADING
    ///////////////////////////////////////////////////////////////////////////

    override fun initData() {
        super.initData()
        siteLogin.check()
    }

    override fun onRetry() {
        super.onRetry()
        siteLogin.check()
    }

    override fun loadData() {
        loadedForGuest = isGuest
        super.loadData()
        //after the clubs: they are what the screen shows first, and the requests leave one by one
        comingNumbers?.start()
    }

    override fun onRefresh() {
        if (loadedForGuest != isGuest) {
            loadForAnotherUser()
            return
        }
        super.onRefresh()
        siteLogin.check()
    }

    override fun onViewReattached() {
        when {
            loadedForGuest == null -> Unit
            //the user signed in or out meanwhile
            loadedForGuest != isGuest -> loadForAnotherUser()
            //maybe back from the sign-in
            siteLogin.isOld -> siteLogin.check()
        }
    }

    private fun loadForAnotherUser() {
        loadAnotherList()
        siteLogin.check()
    }

    private fun onSiteLoginRead(wasOld: Boolean) {
        if (wasOld && !siteLogin.isOld) loadAnotherList()
    }

    fun onSiteLoginClosed() = siteLogin.closeStrip()

    override fun loadPage(page: Int): Single<Page<Club>> {
        val clubs = interactor.getClubs(query, page)
        if (page > 1) return clubs

        //a new list: until its clubs come, those on screen keep their numbers, also when they do not come
        val coming = numbersReader(query)
        comingNumbers?.stop()
        comingNumbers = coming
        return clubs.doOnSuccess {
            numbers?.stop()
            numbers = coming
            comingNumbers = null
        }
    }

    private fun numbersReader(query: String?): ClubNumbersReader {
        lateinit var reader: ClubNumbersReader
        reader = ClubNumbersReader(
                { page -> interactor.getNumbers(query, page).doOnError { Log.w(TAG, "the site's page $page of clubs was not read", it) } },
                onChanged = { if (reader === numbers) showClubs() },
                onRetryFailed = ::showErrorText
        )
        return reader
    }

    override fun showData(show: Boolean, data: List<Club>) {
        clubs = if (show) data.toList() else emptyList()
        numbers?.readFor(clubs.map { it.id })
        super.showData(show, data)
    }

    //the list on screen goes: numbers that come late must not bring it back
    override fun showEmptyProgress(show: Boolean) {
        if (show) clubs = emptyList()
        super.showEmptyProgress(show)
    }

    override fun showEmptyView(show: Boolean) {
        if (show) clubs = emptyList()
        super.showEmptyView(show)
    }

    private fun showClubs() {
        if (clubs.isNotEmpty()) viewState.showData(headerRows + rowsOf(clubs))
    }

    override fun onDestroy() {
        super.onDestroy()
        numbers?.stop()
        comingNumbers?.stop()
    }

    ///////////////////////////////////////////////////////////////////////////
    // TAPS
    ///////////////////////////////////////////////////////////////////////////

    fun onNumbersRetry() {
        numbers?.retry()
    }

    fun onSiteFormClicked() = openSiteForm(NEW_CLUB_FORM, userInteractor, ::loadForAnotherUser)

    override fun onOpenSite() = openSite("/clubs", query?.let { mapOf(SearchConstants.SEARCH to it) }.orEmpty())

    private companion object {
        const val TAG = "Clubs"
        const val FIRST_LOAD_ROWS = 8

        val NEW_CLUB_FORM = SiteForm(R.string.club_create) { "/clubs/new?club%5Bowner_id%5D=$it" }
    }
}
