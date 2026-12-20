package com.gnoemes.shikimori.presentation.view.topic.updates

import android.os.Bundle
import android.view.View
import androidx.core.view.ViewCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.topic.presentation.AnimeUpdateViewModel
import com.gnoemes.shikimori.presentation.presenter.topic.updates.AnimeUpdatesPresenter
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.presentation.view.base.fragment.BasePaginationFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.topic.updates.adapter.AnimeUpdatesAdapter
import com.gnoemes.shikimori.utils.addBackButton
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.showMenuIcons
import javax.inject.Inject

/** «Обновления аниме»: the homepage's block in full. */
class AnimeUpdatesFragment : BasePaginationFragment<AnimeUpdateViewModel, AnimeUpdatesPresenter, AnimeUpdatesView>(), AnimeUpdatesView {

    @Inject
    lateinit var imageLoader: ImageLoader

    @InjectPresenter
    lateinit var updatesPresenter: AnimeUpdatesPresenter

    @ProvidePresenter
    fun providePresenter(): AnimeUpdatesPresenter {
        return presenterProvider.get().apply {
            localRouter = (parentFragment as RouterProvider).localRouter
        }
    }

    companion object {
        fun newInstance() = AnimeUpdatesFragment()
    }

    private val updatesAdapter by lazy { AnimeUpdatesAdapter(imageLoader, getPresenter()::onContentClicked) }

    override val adapter: BasePaginationAdapter
        get() = updatesAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        screenToolbar?.apply {
            addBackButton { getPresenter().onBackPressed() }
            setTitle(R.string.home_updates)
            inflateMenu(R.menu.menu_anime_updates)
            showMenuIcons()
            setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.item_episodes -> getPresenter().onEpisodesClicked()
                    R.id.item_open_in_browser -> getPresenter().onOpenSite()
                }
                true
            }
        }

        defaultList.refreshLayout.setBackgroundColor(view.context.colorAttr(R.attr.colorSurface))
        with(defaultList.recyclerView) {
            adapter = this@AnimeUpdatesFragment.adapter
            layoutManager = LinearLayoutManager(context)
            //with the row's own 8 dp the first poster stands 16 dp under the toolbar, as far as from the side
            setPadding(0, dp(8), 0, dp(8))
            clipToPadding = false
            addOnScrollListener(nextPageListener)
        }
        ViewCompat.setNestedScrollingEnabled(defaultList.recyclerView, false)

        screenErrorView?.setText(R.string.common_error_message)
        screenEmptyView?.setText(R.string.home_updates_empty)
    }

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): AnimeUpdatesPresenter = updatesPresenter

    override fun getFragmentLayout(): Int = R.layout.fragment_default_list

    ///////////////////////////////////////////////////////////////////////////
    // MVP
    ///////////////////////////////////////////////////////////////////////////

    override fun showEpisodesChoice(isOn: Boolean) {
        screenToolbar?.menu?.findItem(R.id.item_episodes)?.isChecked = isOn
    }
}
