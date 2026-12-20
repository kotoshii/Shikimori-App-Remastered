package com.gnoemes.shikimori.presentation.view.home

import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.presentation.presenter.home.HomePresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.base.fragment.TabRootFragment
import com.gnoemes.shikimori.presentation.view.home.adapter.HomeAdapter
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.widgets.VerticalSpaceItemDecorator

class HomeFragment : BaseFragment<HomePresenter, HomeView>(), HomeView, TabRootFragment {

    @InjectPresenter
    lateinit var homePresenter: HomePresenter

    @ProvidePresenter
    fun providePresenter(): HomePresenter {
        return presenterProvider.get().apply {
            localRouter = (parentFragment as RouterProvider).localRouter
        }
    }

    companion object {
        fun newInstance() = HomeFragment()
    }

    private val homeAdapter by lazy { HomeAdapter(getPresenter()::onShortcutClicked, getPresenter()::onTileClicked) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        screenToolbar?.setTitle(R.string.common_main)

        with(defaultList.refreshLayout) {
            setBackgroundColor(view.context.colorAttr(R.attr.colorSurface))
            //no block has data to load yet
            isEnabled = false
        }
        with(defaultList.recyclerView) {
            adapter = homeAdapter
            layoutManager = LinearLayoutManager(context)
            //the blocks stand 16 dp apart: the gap is above each block's title, its other rows bring their own
            addItemDecoration(VerticalSpaceItemDecorator(dp(16), true, firstCustomSpacing = dp(4),
                    ownSpacing = { !homeAdapter.isBlockHeader(it) }))
            clipToPadding = false
            setPadding(0, 0, 0, dp(24))
            //the toolbar stays, as on the topic lists: it has the page's colour, so sliding away it looked like a line of the page
            isNestedScrollingEnabled = false
        }
    }

    override fun onTabRootAction() {
        if (view == null) return
        defaultList.recyclerView.smoothScrollToPosition(0)
    }

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): HomePresenter = homePresenter

    override fun getFragmentLayout(): Int = R.layout.fragment_home

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showPage(rows: List<Any>) = homeAdapter.bindItems(rows)
}
