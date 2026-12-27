package com.gnoemes.shikimori.presentation.view.clubs

import android.os.Bundle
import android.view.View
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.club.domain.Club
import com.gnoemes.shikimori.presentation.presenter.clubs.ClubsPresenter
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseSearchListFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.clubs.adapter.ClubsAdapter
import com.gnoemes.shikimori.utils.images.ImageLoader
import javax.inject.Inject

/** «Клубы»: every club of the site. */
class ClubsFragment : BaseSearchListFragment<Club, ClubsPresenter, ClubsView>(), ClubsView {

    @Inject
    lateinit var imageLoader: ImageLoader

    @InjectPresenter
    lateinit var clubsPresenter: ClubsPresenter

    @ProvidePresenter
    fun providePresenter(): ClubsPresenter = presenterProvider.get().apply {
        localRouter = (parentFragment as RouterProvider).localRouter
    }

    companion object {
        fun newInstance() = ClubsFragment()
    }

    private val clubsAdapter by lazy {
        ClubsAdapter(imageLoader, getPresenter()::onContentClicked, getPresenter()::onSiteFormClicked, getPresenter()::onNumbersRetry)
    }

    override val adapter: BasePaginationAdapter
        get() = clubsAdapter

    override val titleRes = R.string.common_clubs
    override val searchHintRes = R.string.club_search_hint

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        searchListBinding.siteLoginView.bind(R.string.clubs_site_login, getPresenter()::onOpenSite, getPresenter()::onSiteSignIn, getPresenter()::onSiteLoginClosed)
    }

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): ClubsPresenter = clubsPresenter

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    //a list keeps its first row in place, so the failed line of the numbers, which can come above it, would be out of sight. A
    //list with no rows laid out yet is one that Android will scroll back to its place
    override fun showData(data: List<Any>) {
        val list = defaultList.recyclerView
        val isAtTop = list.childCount > 0 && !list.canScrollVertically(-1)
        super<BaseSearchListFragment>.showData(data)
        if (isAtTop) list.scrollToPosition(0)
    }
}
