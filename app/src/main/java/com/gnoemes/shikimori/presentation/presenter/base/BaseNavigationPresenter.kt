package com.gnoemes.shikimori.presentation.presenter.base

import com.gnoemes.shikimori.entity.auth.AuthType
import com.gnoemes.shikimori.entity.common.domain.CommonNavigationData
import com.gnoemes.shikimori.entity.common.domain.Screens
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.contest.domain.ContestNavigationData
import com.gnoemes.shikimori.entity.main.BottomScreens
import com.gnoemes.shikimori.entity.topic.domain.TopicNavigationData
import com.gnoemes.shikimori.entity.search.presentation.SearchNavigationData
import com.gnoemes.shikimori.entity.search.presentation.SearchPayload
import com.gnoemes.shikimori.presentation.view.base.activity.BaseView
import ru.terrakok.cicerone.Router


abstract class BaseNavigationPresenter<View : BaseView> : BasePresenter<View>() {

    //set by the screen, from its tab's RouterProvider. A screen without one must not navigate: this
    //used to fall back to a new Router() that went nowhere, so such a call failed silently; now it
    //throws at once. Errors are shown by the screen itself (BaseNetworkView.showErrorMessage)
    lateinit var localRouter: Router

    override val router: Router
        get() = localRouter

    override fun onBackPressed() = router.exit()

    open fun onAnimeClicked(id: Long) {
        router.navigateTo(Screens.ANIME_DETAILS, id)
    }

    open fun onMangaClicked(id: Long) {
        router.navigateTo(Screens.MANGA_DETAILS, CommonNavigationData(id, Type.MANGA))
    }

    open fun onRanobeClicked(id: Long){
        router.navigateTo(Screens.MANGA_DETAILS, CommonNavigationData(id, Type.RANOBE))
    }

    open fun onCharacterClicked(id: Long) {
        router.navigateTo(Screens.CHARACTER_DETAILS, id)
    }

    open fun onUserClicked(id: Long) {
        router.navigateTo(Screens.USER_DETAILS, id)
    }

    open fun onPersonClicked(id: Long) {
        router.navigateTo(Screens.PERSON_DETAILS, id)
    }

    open fun onTopicClicked(id: Long){
        router.navigateTo(Screens.TOPIC_DETAILS, TopicNavigationData(id))
    }

    open fun onClubClicked(id: Long){
        router.navigateTo(Screens.CLUB_DETAILS, id)
    }

    open fun onContestClicked(id: Long) {
        router.navigateTo(Screens.CONTEST, ContestNavigationData(id))
    }

    /**
     * The catalog filtered by a studio: the title page's studio row and a studio link in user text. The
     * name goes along, so the filter sheet can show which studio the list is limited to (BUGS #13).
     */
    open fun onStudioClicked(id: Long, name: String?) {
        router.navigateTo(BottomScreens.SEARCH, SearchNavigationData(SearchPayload(studioId = id, studioName = name), Type.ANIME))
    }

    open fun onOpenWeb(url: String?) {
        router.navigateTo(Screens.WEB, url)
    }

    /** «Войти» for the site alone: a user of the app whose login on the site has ended. */
    open fun onSiteSignIn() = router.navigateTo(Screens.AUTHORIZATION, AuthType.SITE_SIGN_IN)

    fun onContentClicked(type: Type, id: Long) {
        when (type) {
            Type.ANIME -> onAnimeClicked(id)
            Type.MANGA -> onMangaClicked(id)
            Type.RANOBE -> onRanobeClicked(id)
            Type.CHARACTER -> onCharacterClicked(id)
            Type.USER -> onUserClicked(id)
            Type.PERSON -> onPersonClicked(id)
            Type.TOPIC -> onTopicClicked(id)
            Type.CLUB -> onClubClicked(id)
            Type.CONTEST -> onContestClicked(id)
            else -> Unit
        }
    }

}