package com.gnoemes.shikimori.presentation.view.tierlist.results

import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.app.domain.AppExtras
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistResultRow
import com.gnoemes.shikimori.entity.tierlist.presentation.TierlistResultsNavigationData
import com.gnoemes.shikimori.presentation.presenter.tierlist.TierlistResultsPresenter
import com.gnoemes.shikimori.presentation.view.base.fragment.BaseFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.tierlist.adapter.TierlistResultsAdapter
import com.gnoemes.shikimori.utils.addBackButton
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.showCount
import com.gnoemes.shikimori.utils.showMenuIcons
import com.gnoemes.shikimori.utils.withArgs
import javax.inject.Inject

/** «Топ участников»: a tierlist's block in full. */
class TierlistResultsFragment : BaseFragment<TierlistResultsPresenter, TierlistResultsView>(), TierlistResultsView {

    @Inject
    lateinit var imageLoader: ImageLoader

    @InjectPresenter
    lateinit var resultsPresenter: TierlistResultsPresenter

    @ProvidePresenter
    fun providePresenter(): TierlistResultsPresenter = presenterProvider.get().apply {
        localRouter = (parentFragment as RouterProvider).localRouter
        data = requireNotNull(arguments?.getParcelable<TierlistResultsNavigationData>(AppExtras.ARGUMENT_TIERLIST_RESULTS))
    }

    companion object {
        fun newInstance(data: TierlistResultsNavigationData) =
                TierlistResultsFragment().withArgs { putParcelable(AppExtras.ARGUMENT_TIERLIST_RESULTS, data) }
    }

    private val resultsAdapter by lazy { TierlistResultsAdapter(imageLoader, getPresenter()::onContentClicked) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        screenToolbar?.apply {
            addBackButton { getPresenter().onBackPressed() }
            setTitle(R.string.tierlist_results)
            inflateMenu(R.menu.menu_browser)
            showMenuIcons()
            setOnMenuItemClickListener {
                if (it.itemId == R.id.item_open_in_browser) getPresenter().onOpenSite()
                true
            }
        }

        with(defaultList.refreshLayout) {
            setBackgroundColor(view.context.colorAttr(R.attr.colorSurface))
            //nothing here loads
            isEnabled = false
        }
        with(defaultList.recyclerView) {
            adapter = resultsAdapter
            layoutManager = LinearLayoutManager(context)
            //with the row's own 8 dp the first poster stands 16 dp under the toolbar, as far as from the side
            setPadding(0, dp(8), 0, dp(8))
            clipToPadding = false
            //the toolbar stays, as on the tierlist's page
            isNestedScrollingEnabled = false
        }
    }

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): TierlistResultsPresenter = resultsPresenter

    override fun getFragmentLayout(): Int = R.layout.fragment_default_list

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showResults(results: List<TierlistResultRow>) {
        screenToolbar?.showCount(results.size)
        resultsAdapter.bindItems(results)
    }
}
