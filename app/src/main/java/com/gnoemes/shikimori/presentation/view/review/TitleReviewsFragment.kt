package com.gnoemes.shikimori.presentation.view.review

import android.os.Bundle
import android.view.View
import androidx.core.view.doOnLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentPagerAdapter
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.databinding.FragmentTitleReviewsBinding
import com.gnoemes.shikimori.databinding.LayoutTabsBinding
import com.gnoemes.shikimori.entity.app.domain.AppExtras
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.entity.review.domain.TitleReviewsNavigationData
import com.gnoemes.shikimori.presentation.presenter.review.TitleReviewsPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.utils.addBackButton
import com.gnoemes.shikimori.utils.listNameRes
import com.gnoemes.shikimori.utils.showMenuIcons
import com.gnoemes.shikimori.utils.withArgs
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.tabs.TabLayout
import ru.terrakok.cicerone.Navigator
import ru.terrakok.cicerone.Router

/** «Отзывы» of a title: a tab for all of them and one for each opinion ([TitleReviewsTabFragment]), which navigate through this page. */
class TitleReviewsFragment : BaseFragment<TitleReviewsPresenter, TitleReviewsView>(), TitleReviewsView, RouterProvider {

    @InjectPresenter
    lateinit var reviewsPresenter: TitleReviewsPresenter

    @ProvidePresenter
    fun providePresenter(): TitleReviewsPresenter = presenterProvider.get().apply {
        localRouter = this@TitleReviewsFragment.localRouter
        data = navigationData
    }

    companion object {
        //all the reviews first
        private val TABS: List<ReviewOpinion?> = listOf(null) + ReviewOpinion.values()

        fun newInstance(data: TitleReviewsNavigationData) =
                TitleReviewsFragment().withArgs { putParcelable(AppExtras.ARGUMENT_TITLE_REVIEWS, data) }
    }

    private val navigationData: TitleReviewsNavigationData
        get() = requireNotNull(requireArguments().getParcelable(AppExtras.ARGUMENT_TITLE_REVIEWS))

    private val binding by viewBinding(FragmentTitleReviewsBinding::bind)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        screenToolbar?.apply {
            addBackButton { getPresenter().onBackPressed() }
            setTitle(R.string.reviews)
            subtitle = navigationData.name
            inflateMenu(R.menu.menu_browser)
            showMenuIcons()
            setOnMenuItemClickListener {
                if (it.itemId == R.id.item_open_in_browser) getPresenter().onOpenSite(TABS[binding.tabsPager.currentItem])
                true
            }
            (layoutParams as AppBarLayout.LayoutParams).scrollFlags = 0
        }

        with(binding.tabsPager) {
            adapter = TabsAdapter()
            //each tab keeps its list and its place
            offscreenPageLimit = TABS.size - 1
        }
        (screenToolbar?.parent as? AppBarLayout)?.let { appBar ->
            //a part of the bar: its shadow is under them
            LayoutTabsBinding.inflate(layoutInflater, appBar, true).tabsView.setupWithViewPager(binding.tabsPager)
        }
    }

    override fun showAll() = openTab(null)

    override fun showMoved(opinion: ReviewOpinion) {
        if (!isOpen(null)) openTab(opinion)
    }

    private fun openTab(opinion: ReviewOpinion?) {
        val position = TABS.indexOf(opinion)
        binding.tabsPager.currentItem = position
        //the bar of a new view has no widths yet to scroll by, and goes back to its old place: the tab can be out of sight there
        screenView<TabLayout>(R.id.tabsView)?.let { tabs -> tabs.doOnLayout { tabs.setScrollPosition(position, 0f, true) } }
    }

    /** Whether the tab of [opinion] is the one on screen. The pager tells its tabs too, but only once it is laid out. */
    fun isOpen(opinion: ReviewOpinion?): Boolean = TABS[binding.tabsPager.currentItem] == opinion

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): TitleReviewsPresenter = reviewsPresenter

    override fun getFragmentLayout(): Int = R.layout.fragment_title_reviews

    override val localRouter: Router
        get() = (parentFragment as RouterProvider).localRouter

    override val localNavigator: Navigator
        get() = (parentFragment as RouterProvider).localNavigator

    private inner class TabsAdapter : FragmentPagerAdapter(childFragmentManager) {

        override fun getCount(): Int = TABS.size

        override fun getItem(position: Int): Fragment = TitleReviewsTabFragment.newInstance(navigationData, TABS[position])

        override fun getPageTitle(position: Int): CharSequence = getString(TABS[position].listNameRes)
    }
}
