package com.gnoemes.shikimori.presentation.presenter.clubs

import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.domain.club.ClubInteractor
import com.gnoemes.shikimori.domain.user.UserInteractor
import com.gnoemes.shikimori.entity.anime.domain.Screenshot
import com.gnoemes.shikimori.entity.anime.domain.ScreenshotsNavigationData
import com.gnoemes.shikimori.entity.club.domain.ClubListNavigationData
import com.gnoemes.shikimori.entity.club.domain.ClubPart
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.Screens
import com.gnoemes.shikimori.entity.common.presentation.GridCellSkeleton
import com.gnoemes.shikimori.entity.common.presentation.SkeletonItem
import com.gnoemes.shikimori.entity.common.presentation.UserRowSkeleton
import com.gnoemes.shikimori.presentation.presenter.base.BasePaginationPresenter
import com.gnoemes.shikimori.presentation.presenter.clubs.converter.ClubPageConverter
import com.gnoemes.shikimori.presentation.presenter.clubs.converter.UserClubViewModelConverter
import com.gnoemes.shikimori.presentation.presenter.user.converter.UserRowConverter
import com.gnoemes.shikimori.presentation.view.clubs.list.ClubListView
import com.gnoemes.shikimori.utils.siteUrl
import io.reactivex.Single
import javax.inject.Inject

/** A part of a club's page in full: its titles, characters, members, pictures, or the clubs it links to. */
@InjectViewState
class ClubListPresenter @Inject constructor(
        private val interactor: ClubInteractor,
        private val userInteractor: UserInteractor,
        private val cardConverter: ClubPageConverter,
        private val userConverter: UserRowConverter,
        private val clubConverter: UserClubViewModelConverter
) : BasePaginationPresenter<Any, ClubListView>() {

    lateinit var data: ClubListNavigationData

    //the signed-in user the list was loaded for, as a private club is only for its members; null for a guest
    private var loadedFor: Long? = null

    //those on screen
    private var pictures: List<Screenshot> = emptyList()

    override val galleryName: String
        get() = data.clubName

    override val firstLoadRows: List<SkeletonItem>
        get() = when (data.part) {
            ClubPart.MEMBERS, ClubPart.CLUBS -> List(FIRST_LOAD_ROWS) { UserRowSkeleton }
            ClubPart.PICTURES -> List(FIRST_LOAD_PICTURES) { GridCellSkeleton }
            else -> List(FIRST_LOAD_POSTERS) { GridCellSkeleton }
        }

    override fun loadData() {
        loadedFor = userInteractor.getSignedInUserId()
        super.loadData()
    }

    override fun onViewReattached() {
        if (loadedFor != userInteractor.getSignedInUserId()) loadAnew()
    }

    override fun getPaginatorRequestFactory(): (Int) -> Single<Page<Any>> = { page ->
        val id = data.clubId
        when (data.part) {
            ClubPart.ANIME -> interactor.getAnimes(id, page).toRows(cardConverter::convertPosters)
            ClubPart.MANGA -> interactor.getMangas(id, page).toRows(cardConverter::convertPosters)
            ClubPart.RANOBE -> interactor.getRanobe(id, page).toRows(cardConverter::convertPosters)
            ClubPart.CHARACTERS -> interactor.getCharacters(id, page).toRows(cardConverter::convertPosters)
            ClubPart.MEMBERS -> interactor.getMembers(id, page).toRows(userConverter::convert)
            ClubPart.CLUBS -> interactor.getLinkedClubs(id, page).toRows(clubConverter::apply)
            ClubPart.PICTURES -> interactor.getPictures(id, page).toRows { it }
            ClubPart.TOPICS, ClubPart.COLLECTIONS, ClubPart.COMMENTS, ClubPart.PAGES -> error("${data.part} is no list of this screen")
        }
    }

    private fun <T> Single<Page<T>>.toRows(convert: (List<T>) -> List<Any>): Single<Page<Any>> = map { it.map(convert) }

    override fun showData(show: Boolean, data: List<Any>) {
        pictures = data.filterIsInstance<Screenshot>()
        super.showData(show, data)
    }

    fun onPictureClicked(picture: Screenshot) =
            router.navigateTo(Screens.SCREENSHOTS, ScreenshotsNavigationData(pictures.indexOf(picture), pictures, galleryName))

    fun onOpenSite() = onOpenWeb(data.part.siteUrl(data.clubId))

    private companion object {
        const val FIRST_LOAD_ROWS = 8
        const val FIRST_LOAD_POSTERS = 9
        const val FIRST_LOAD_PICTURES = 28
    }
}
