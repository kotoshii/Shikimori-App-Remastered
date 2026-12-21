package com.gnoemes.shikimori.presentation.presenter.tierlist

import android.util.Log
import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.domain.tierlist.TierlistInteractor
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.Screens
import com.gnoemes.shikimori.entity.common.presentation.SkeletonItem
import com.gnoemes.shikimori.entity.common.presentation.UserRowSkeleton
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistNavigationData
import com.gnoemes.shikimori.entity.user.presentation.FriendViewModel
import com.gnoemes.shikimori.presentation.presenter.base.BasePaginationPresenter
import com.gnoemes.shikimori.presentation.view.tierlist.fillers.TierlistFillersView
import com.gnoemes.shikimori.utils.appendHostIfNeed
import io.reactivex.Single
import javax.inject.Inject

/** Everyone who has filled a tierlist. A tap on one opens the tierlist with that user's board. */
@InjectViewState
class TierlistFillersPresenter @Inject constructor(
        private val interactor: TierlistInteractor
) : BasePaginationPresenter<FriendViewModel, TierlistFillersView>() {

    lateinit var data: TierlistNavigationData

    //past it the site gives the same page again
    private var lastPage = Int.MAX_VALUE

    override val firstLoadRows: List<SkeletonItem> = List(FIRST_LOAD_ROWS) { UserRowSkeleton }

    override fun getPaginatorRequestFactory(): (Int) -> Single<Page<FriendViewModel>> = { page: Int ->
        //after a refresh that failed the paginator no longer knows that the list has ended, and asks for one page more
        if (page > lastPage) Single.just(Page(emptyList(), isLast = true))
        else interactor.getFillers(data.id, page, data.isCensored).map { fillers ->
            lastPage = if (fillers.page.isLast) page else Int.MAX_VALUE
            viewState.showFillersCount(fillers.count)
            fillers.page.map { users -> users.map { FriendViewModel(it.id, it.avatarUrl, it.nickname, lastOnline = null) } }
        }
    }

    //a page that could not be read has no message, and it is not an empty list: the error view with «Повторить»
    override fun showEmptyError(show: Boolean, throwable: Throwable?) {
        if (!show || throwable == null || errorMessage(throwable) != null) {
            super.showEmptyError(show, throwable)
            return
        }
        Log.e("Tierlist", "those who have filled ${data.id} did not load", throwable)
        viewState.showContent(false)
        viewState.showNetworkView()
    }

    override fun onUserClicked(id: Long) = router.navigateTo(Screens.TIERLIST, data.copy(userId = id))

    fun onOpenSite() = onOpenWeb("/tierlists/${data.id}/fillers".appendHostIfNeed())

    private companion object {
        const val FIRST_LOAD_ROWS = 8
    }
}
