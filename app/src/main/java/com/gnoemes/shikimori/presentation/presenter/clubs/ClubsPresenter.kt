package com.gnoemes.shikimori.presentation.presenter.clubs

import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.domain.club.ClubInteractor
import com.gnoemes.shikimori.domain.user.UserInteractor
import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.SearchConstants
import com.gnoemes.shikimori.entity.common.presentation.SkeletonItem
import com.gnoemes.shikimori.entity.common.presentation.UserRowSkeleton
import com.gnoemes.shikimori.entity.topic.presentation.TopicSiteFormRow
import com.gnoemes.shikimori.presentation.presenter.base.BaseSearchListPresenter
import com.gnoemes.shikimori.presentation.presenter.clubs.converter.UserClubViewModelConverter
import com.gnoemes.shikimori.presentation.view.clubs.ClubsView
import com.gnoemes.shikimori.utils.SiteForm
import io.reactivex.Single
import javax.inject.Inject

/** «Клубы»: every club, the latest talked about first, with a search by name. A user's own clubs: `UserClubsPresenter`. */
@InjectViewState
class ClubsPresenter @Inject constructor(
        private val interactor: ClubInteractor,
        private val userInteractor: UserInteractor,
        private val converter: UserClubViewModelConverter
) : BaseSearchListPresenter<Club, ClubsView>() {

    //whether the list on screen was loaded for a guest, who gets no 18+ and no private clubs; null before the first load
    private var loadedForGuest: Boolean? = null

    private val isGuest: Boolean
        get() = !userInteractor.isSignedIn()

    private val query: String?
        get() = typedSearch.query?.trim()

    override val firstLoadRows: List<SkeletonItem> = List(FIRST_LOAD_ROWS) { UserRowSkeleton }

    /** The site lets only a signed-in user fill in its form. A search has nothing to do with a new club. */
    override val headerRows: List<Any>
        get() = if (isGuest || query != null) emptyList() else listOf(TopicSiteFormRow(NEW_CLUB_FORM.name))

    override fun rowsOf(data: List<Club>): List<Any> = converter.apply(data)

    ///////////////////////////////////////////////////////////////////////////
    // LOADING
    ///////////////////////////////////////////////////////////////////////////

    override fun loadData() {
        loadedForGuest = isGuest
        super.loadData()
    }

    override fun onRefresh() {
        if (loadedForGuest != isGuest) loadAnotherList() else super.onRefresh()
    }

    //the user signed in or out meanwhile
    override fun onViewReattached() {
        if (loadedForGuest != null && loadedForGuest != isGuest) loadAnotherList()
    }

    override fun loadPage(page: Int): Single<Page<Club>> = interactor.getClubs(query, page)

    ///////////////////////////////////////////////////////////////////////////
    // TAPS
    ///////////////////////////////////////////////////////////////////////////

    fun onSiteFormClicked() = openSiteForm(NEW_CLUB_FORM, userInteractor, ::loadAnotherList)

    override fun onOpenSite() = openSite("/clubs", query?.let { mapOf(SearchConstants.SEARCH to it) }.orEmpty())

    private companion object {
        const val FIRST_LOAD_ROWS = 8

        val NEW_CLUB_FORM = SiteForm(R.string.club_create) { "/clubs/new?club%5Bowner_id%5D=$it" }
    }
}
