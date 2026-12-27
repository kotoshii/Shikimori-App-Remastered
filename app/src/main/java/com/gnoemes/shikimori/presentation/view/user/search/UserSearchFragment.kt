package com.gnoemes.shikimori.presentation.view.user.search

import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.user.presentation.FriendViewModel
import com.gnoemes.shikimori.presentation.presenter.user.UserSearchPresenter
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseSearchListFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.friends.adapter.UserRowsAdapter
import com.gnoemes.shikimori.utils.images.ImageLoader
import javax.inject.Inject

/** «Пользователи»: a search for users by the nickname. */
class UserSearchFragment : BaseSearchListFragment<FriendViewModel, UserSearchPresenter, UserSearchView>(), UserSearchView {

    @Inject
    lateinit var imageLoader: ImageLoader

    @InjectPresenter
    lateinit var userSearchPresenter: UserSearchPresenter

    @ProvidePresenter
    fun providePresenter(): UserSearchPresenter = presenterProvider.get().apply {
        localRouter = (parentFragment as RouterProvider).localRouter
    }

    companion object {
        fun newInstance() = UserSearchFragment()
    }

    private val usersAdapter by lazy { UserRowsAdapter(imageLoader, getPresenter()::onContentClicked) }

    override val adapter: BasePaginationAdapter
        get() = usersAdapter

    override val titleRes = R.string.common_users
    override val searchHintRes = R.string.user_search_hint

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): UserSearchPresenter = userSearchPresenter

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showHint(show: Boolean) {
        screenEmptyView?.apply {
            setIcon(if (show) R.drawable.ic_search else null)
            setText(if (show) R.string.user_search_empty else R.string.search_nothing)
        }
        //a pull has nothing to load then
        defaultList.refreshLayout.isEnabled = !show
    }

    //posted: the screen before this one puts the keyboard away as its view goes
    override fun focusSearch() = postViewAction { searchListBinding.listView.toolbarCard.searchView.isIconified = false }
}
