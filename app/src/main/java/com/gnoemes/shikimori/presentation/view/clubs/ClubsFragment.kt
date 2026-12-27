package com.gnoemes.shikimori.presentation.view.clubs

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

    private val clubsAdapter by lazy { ClubsAdapter(imageLoader, getPresenter()::onContentClicked, getPresenter()::onSiteFormClicked) }

    override val adapter: BasePaginationAdapter
        get() = clubsAdapter

    override val titleRes = R.string.common_clubs
    override val searchHintRes = R.string.club_search_hint

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): ClubsPresenter = clubsPresenter
}
