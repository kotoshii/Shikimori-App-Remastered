package com.gnoemes.shikimori.presentation.view.contest.list

import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.contest.domain.Contest
import com.gnoemes.shikimori.presentation.presenter.contest.ContestsPresenter
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.presentation.view.base.fragment.BasePaginationFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.contest.list.adapter.ContestsAdapter
import com.gnoemes.shikimori.utils.addBackButton
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.showMenuIcons

/** «Турниры»: all the contests of the site. */
class ContestsFragment : BasePaginationFragment<Contest, ContestsPresenter, ContestsView>(), ContestsView {

    @InjectPresenter
    lateinit var contestsPresenter: ContestsPresenter

    @ProvidePresenter
    fun providePresenter(): ContestsPresenter = presenterProvider.get().apply {
        localRouter = (parentFragment as RouterProvider).localRouter
    }

    companion object {
        fun newInstance() = ContestsFragment()
    }

    private val contestsAdapter by lazy { ContestsAdapter(getPresenter()::onContestClicked, getPresenter()::onProposalsClicked) }

    override val adapter: BasePaginationAdapter
        get() = contestsAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        screenToolbar?.apply {
            addBackButton { getPresenter().onBackPressed() }
            setTitle(R.string.forum_contests)
            inflateMenu(R.menu.menu_browser)
            showMenuIcons()
            setOnMenuItemClickListener {
                if (it.itemId == R.id.item_open_in_browser) getPresenter().onOpenSite()
                true
            }
        }

        defaultList.refreshLayout.setBackgroundColor(view.context.colorAttr(R.attr.colorSurface))
        with(defaultList.recyclerView) {
            adapter = this@ContestsFragment.adapter
            layoutManager = LinearLayoutManager(context)
            setPadding(0, 0, 0, dp(8))
            clipToPadding = false
            addOnScrollListener(nextPageListener)
            //animated, the grey rows of a loading page lay over the new ones for a moment
            itemAnimator = null
            //the toolbar stays, as in the lists of topics
            isNestedScrollingEnabled = false
        }

        screenErrorView?.setText(R.string.common_error_message)
    }

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): ContestsPresenter = contestsPresenter

    override fun getFragmentLayout(): Int = R.layout.fragment_default_list
}
