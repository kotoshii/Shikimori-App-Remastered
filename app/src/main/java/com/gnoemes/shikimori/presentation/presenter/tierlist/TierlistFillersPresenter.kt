package com.gnoemes.shikimori.presentation.presenter.tierlist

import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.domain.tierlist.TierlistInteractor
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.Screens
import com.gnoemes.shikimori.entity.common.presentation.SkeletonItem
import com.gnoemes.shikimori.entity.common.presentation.UserRowSkeleton
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistNavigationData
import com.gnoemes.shikimori.entity.user.presentation.FriendViewModel
import com.gnoemes.shikimori.presentation.presenter.base.SitePaginationPresenter
import com.gnoemes.shikimori.presentation.view.tierlist.fillers.TierlistFillersView
import com.gnoemes.shikimori.utils.appendHostIfNeed
import io.reactivex.Single
import javax.inject.Inject

/** Everyone who has filled a tierlist. A tap on one opens the tierlist with that user's board. */
@InjectViewState
class TierlistFillersPresenter @Inject constructor(
        private val interactor: TierlistInteractor
) : SitePaginationPresenter<FriendViewModel, TierlistFillersView>() {

    lateinit var data: TierlistNavigationData

    override val firstLoadRows: List<SkeletonItem> = List(FIRST_LOAD_ROWS) { UserRowSkeleton }

    override fun loadPage(page: Int): Single<Page<FriendViewModel>> =
            interactor.getFillers(data.id, page, data.isCensored).map { fillers ->
                viewState.showFillersCount(fillers.count)
                fillers.page.map { users -> users.map { FriendViewModel(it.id, it.avatarUrl, it.nickname, lastOnline = null) } }
            }

    override fun onUserClicked(id: Long) = router.navigateTo(Screens.TIERLIST, data.copy(userId = id))

    fun onOpenSite() = onOpenWeb("/tierlists/${data.id}/fillers".appendHostIfNeed())

    private companion object {
        const val FIRST_LOAD_ROWS = 8
    }
}
