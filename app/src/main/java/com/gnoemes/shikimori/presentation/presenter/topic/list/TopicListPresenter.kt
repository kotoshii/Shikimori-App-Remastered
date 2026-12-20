package com.gnoemes.shikimori.presentation.presenter.topic.list

import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.domain.topic.TopicInteractor
import com.gnoemes.shikimori.domain.user.UserInteractor
import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.entity.common.presentation.SkeletonItem
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardSkeleton
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicSiteFormRow
import com.gnoemes.shikimori.presentation.presenter.base.BasePaginationPresenter
import com.gnoemes.shikimori.presentation.presenter.topic.converter.TopicViewModelConverter
import com.gnoemes.shikimori.presentation.presenter.topic.provider.TopicResourceProvider
import com.gnoemes.shikimori.presentation.view.topic.list.TopicListView
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.utils.appendHostIfNeed
import com.gnoemes.shikimori.utils.siteForm
import com.gnoemes.shikimori.utils.siteUrl
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import javax.inject.Inject

@InjectViewState
class TopicListPresenter @Inject constructor(
        private val interactor: TopicInteractor,
        private val userInteractor: UserInteractor,
        private val converter: TopicViewModelConverter,
        private val topicResourceProvider: TopicResourceProvider
) : BasePaginationPresenter<TopicCardViewModel, TopicListView>() {

    lateinit var type: ForumType

    //whether the list on screen was loaded for a guest; null before the first load
    private var loadedForGuest: Boolean? = null

    private val isGuest: Boolean
        get() = !userInteractor.isSignedIn()

    /** Nearly every news has a picture, so its skeleton has one too. */
    val hasPictures: Boolean
        get() = type == ForumType.NEWS

    /** A critique or an article comes with its whole text, about 200 KB each: fewer of them at a time. */
    private val pageSize: Int
        get() = when (type) {
            ForumType.CRITIQUES -> 5
            ForumType.ARTICLES -> 10
            else -> Constants.DEFAULT_LIMIT
        }

    override val firstLoadRows: List<SkeletonItem>
        get() = List(FIRST_LOAD_CARDS) { TopicCardSkeleton(it, hasPictures) }

    /** The site lets only a signed-in user fill in its form. */
    override val headerRows: List<Any>
        get() = if (isGuest) emptyList() else listOfNotNull(type.siteForm?.let { TopicSiteFormRow(it.name) })

    override fun initData() {
        super.initData()

        viewState.setTitle(topicResourceProvider.getTopicName(type))

        if (type == ForumType.MY_CLUBS) viewState.setMyClubsEmptyText()
    }

    override fun loadData() {
        loadedForGuest = isGuest
        super.loadData()
    }

    //the user signed in or out meanwhile: the site's form is for a signed-in user, and so is the site's 18+ setting,
    //which decides the topics the api sends
    override fun onViewReattached() {
        if (loadedForGuest != null && loadedForGuest != isGuest) loadAnew()
    }

    /** Another list in this one's place: its first page with its skeletons, not a refresh over the old rows. */
    private fun loadAnew() {
        destroyPaginator()
        //the error or the empty view in the old list's place
        showEmptyError(false, null)
        loadData()
    }

    //the cards' previews are read from the topics' HTML, which takes a while on a long post: off the main thread
    override fun getPaginatorRequestFactory(): (Int) -> Single<Page<TopicCardViewModel>> {
        return { page: Int ->
            interactor.getList(type, page, pageSize)
                    .observeOn(Schedulers.computation())
                    .map { page -> page.map { converter.convertCards(it, withForum = type == ForumType.ALL) } }
                    .observeOn(AndroidSchedulers.mainThread())
        }
    }

    fun onOpenSite() = onOpenWeb(type.siteUrl)

    fun onSiteFormClicked() {
        val form = type.siteForm ?: return

        //the app has signed the user out since the list was loaded
        if (isGuest) {
            viewState.showErrorMessage(commonResources.needAuth)
            loadAnew()
            return
        }

        userInteractor.getMyUserId()
                .subscribe({ onOpenWeb(form.path(it).appendHostIfNeed()) }, this::showErrorOverContent)
                .addToDisposables()
    }

    private companion object {
        const val FIRST_LOAD_CARDS = 5
    }
}
