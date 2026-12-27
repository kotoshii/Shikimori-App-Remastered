package com.gnoemes.shikimori.presentation.presenter.user

import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.domain.user.UserInteractor
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.SearchConstants
import com.gnoemes.shikimori.entity.common.presentation.SkeletonItem
import com.gnoemes.shikimori.entity.common.presentation.UserRowSkeleton
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.gnoemes.shikimori.entity.user.presentation.FriendViewModel
import com.gnoemes.shikimori.presentation.presenter.base.BaseSearchListPresenter
import com.gnoemes.shikimori.presentation.view.user.search.UserSearchView
import com.gnoemes.shikimori.utils.date.DateTimeConverter
import io.reactivex.Single
import javax.inject.Inject

/** «Пользователи»: users by the nickname. */
@InjectViewState
class UserSearchPresenter @Inject constructor(
        private val interactor: UserInteractor,
        private val dateConverter: DateTimeConverter
) : BaseSearchListPresenter<FriendViewModel, UserSearchView>() {

    override val firstLoadRows: List<SkeletonItem> = List(FIRST_LOAD_ROWS) { UserRowSkeleton }

    private val query: String?
        get() = typedSearch.query?.trim()

    override fun initData() {
        super.initData()
        viewState.focusSearch()
    }

    //with no text there is no list: the api would give the newest accounts
    override fun loadData() {
        val isSearching = query != null
        viewState.showHint(!isSearching)
        if (isSearching) {
            super.loadData()
            return
        }
        viewState.onHideLoading()
        showEmptyView(true)
    }

    override fun loadPage(page: Int): Single<Page<FriendViewModel>> =
            interactor.searchUsers(query.orEmpty(), page).map { it.map { users -> users.map(::convertUser) } }

    private fun convertUser(user: UserBrief): FriendViewModel {
        val lastOnline = dateConverter.convertLastOnline(user.dateLastOnline)
        return FriendViewModel(user.id, user.image.x160, user.nickname.trim(), lastOnline.text, lastOnline.isOnline)
    }

    override fun onOpenSite() = openSite("/users", query?.let { mapOf(SearchConstants.SEARCH to it) }.orEmpty())

    private companion object {
        const val FIRST_LOAD_ROWS = 8
    }
}
