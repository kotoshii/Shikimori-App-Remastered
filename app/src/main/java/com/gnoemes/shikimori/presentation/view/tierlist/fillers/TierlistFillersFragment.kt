package com.gnoemes.shikimori.presentation.view.tierlist.fillers

import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.app.domain.AppExtras
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistNavigationData
import com.gnoemes.shikimori.entity.user.presentation.FriendViewModel
import com.gnoemes.shikimori.presentation.presenter.tierlist.TierlistFillersPresenter
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.presentation.view.base.fragment.BasePaginationFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.friends.adapter.UserRowsAdapter
import com.gnoemes.shikimori.utils.addBackButton
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.showCount
import com.gnoemes.shikimori.utils.showMenuIcons
import com.gnoemes.shikimori.utils.withArgs
import javax.inject.Inject

/** «Заполнили»: everyone who has filled a tierlist. */
class TierlistFillersFragment : BasePaginationFragment<FriendViewModel, TierlistFillersPresenter, TierlistFillersView>(), TierlistFillersView {

    @Inject
    lateinit var imageLoader: ImageLoader

    @InjectPresenter
    lateinit var fillersPresenter: TierlistFillersPresenter

    @ProvidePresenter
    fun providePresenter(): TierlistFillersPresenter = presenterProvider.get().apply {
        localRouter = (parentFragment as RouterProvider).localRouter
        data = requireNotNull(arguments?.getParcelable<TierlistNavigationData>(AppExtras.ARGUMENT_TIERLIST))
    }

    companion object {
        fun newInstance(data: TierlistNavigationData) =
                TierlistFillersFragment().withArgs { putParcelable(AppExtras.ARGUMENT_TIERLIST, data) }
    }

    private val fillersAdapter by lazy { UserRowsAdapter(imageLoader, getPresenter()::onContentClicked) }

    override val adapter: BasePaginationAdapter
        get() = fillersAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        screenToolbar?.apply {
            addBackButton { getPresenter().onBackPressed() }
            setTitle(R.string.tierlist_fillers)
            inflateMenu(R.menu.menu_browser)
            showMenuIcons()
            setOnMenuItemClickListener {
                if (it.itemId == R.id.item_open_in_browser) getPresenter().onOpenSite()
                true
            }
        }

        defaultList.refreshLayout.setBackgroundColor(view.context.colorAttr(R.attr.colorSurface))
        with(defaultList.recyclerView) {
            adapter = this@TierlistFillersFragment.adapter
            layoutManager = LinearLayoutManager(context)
            //with the row's own 12 dp the first picture stands 16 dp under the toolbar, as far as from the side
            setPadding(0, dp(4), 0, dp(4))
            clipToPadding = false
            addOnScrollListener(nextPageListener)
            //the toolbar stays, as on the tierlist's page
            isNestedScrollingEnabled = false
        }

        screenErrorView?.setText(R.string.common_error_message)
    }

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): TierlistFillersPresenter = fillersPresenter

    override fun getFragmentLayout(): Int = R.layout.fragment_default_list

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showFillersCount(count: Int) {
        screenToolbar?.showCount(count)
    }
}
