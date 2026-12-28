package com.gnoemes.shikimori.presentation.view.clubs.list

import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.arellomobile.mvp.presenter.InjectPresenter
import com.arellomobile.mvp.presenter.ProvidePresenter
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.app.domain.AppExtras
import com.gnoemes.shikimori.entity.club.domain.ClubListNavigationData
import com.gnoemes.shikimori.entity.club.domain.ClubPart
import com.gnoemes.shikimori.presentation.presenter.clubs.ClubListPresenter
import com.gnoemes.shikimori.presentation.view.base.adapter.BasePaginationAdapter
import com.gnoemes.shikimori.presentation.view.base.fragment.BasePaginationFragment
import com.gnoemes.shikimori.presentation.view.base.fragment.RouterProvider
import com.gnoemes.shikimori.presentation.view.clubs.list.adapter.LinkedClubsAdapter
import com.gnoemes.shikimori.presentation.view.clubs.list.adapter.PicturesAdapter
import com.gnoemes.shikimori.presentation.view.common.adapter.GridCells
import com.gnoemes.shikimori.presentation.view.friends.adapter.UserRowsAdapter
import com.gnoemes.shikimori.presentation.view.search.adapter.PosterGridAdapter
import com.gnoemes.shikimori.presentation.view.topic.details.adapter.TopicPosterGrid
import com.gnoemes.shikimori.utils.addBackButton
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dp
import com.gnoemes.shikimori.utils.images.ImageLoader
import com.gnoemes.shikimori.utils.nameRes
import com.gnoemes.shikimori.utils.showMenuIcons
import com.gnoemes.shikimori.utils.widgets.GridItemDecorator
import com.gnoemes.shikimori.utils.withArgs
import javax.inject.Inject

/** A part of a club's page in full. Its topics and its collections: `TopicListFragment`. */
class ClubListFragment : BasePaginationFragment<Any, ClubListPresenter, ClubListView>(), ClubListView {

    @Inject
    lateinit var imageLoader: ImageLoader

    @InjectPresenter
    lateinit var listPresenter: ClubListPresenter

    @ProvidePresenter
    fun providePresenter(): ClubListPresenter = presenterProvider.get().apply {
        localRouter = (parentFragment as RouterProvider).localRouter
        data = navigationData
    }

    companion object {
        private const val PICTURE_COLUMNS = 4
        private const val PICTURE_DP = 88
        private const val PICTURES_GAP_DP = 4

        fun newInstance(data: ClubListNavigationData) =
                ClubListFragment().withArgs { putParcelable(AppExtras.ARGUMENT_CLUB_LIST, data) }
    }

    private val navigationData: ClubListNavigationData
        get() = requireNotNull(requireArguments().getParcelable(AppExtras.ARGUMENT_CLUB_LIST))

    private val posters by lazy { TopicPosterGrid(resources.configuration.screenWidthDp) }

    /** As on the club's page, and more on a wide screen: the api's small pictures are 178 px wide, and bigger cells would blur them. */
    private val pictureColumns: Int
        get() = ((resources.configuration.screenWidthDp - PICTURES_GAP_DP) / (PICTURE_DP + PICTURES_GAP_DP)).coerceAtLeast(PICTURE_COLUMNS)

    /** Null for the parts that are a list of rows. */
    private val cells: GridCells? by lazy {
        when (navigationData.part) {
            ClubPart.MEMBERS, ClubPart.CLUBS -> null
            ClubPart.PICTURES -> GridCells(pictureColumns, gapDp = PICTURES_GAP_DP, sidesDp = PICTURES_GAP_DP)
            else -> GridCells(posters.columns, gapDp = 8, sidesDp = 16)
        }
    }

    private val listAdapter: BasePaginationAdapter by lazy {
        val cells = cells
        when (val part = navigationData.part) {
            ClubPart.MEMBERS -> UserRowsAdapter(imageLoader, getPresenter()::onContentClicked)
            ClubPart.CLUBS -> LinkedClubsAdapter(imageLoader, getPresenter()::onContentClicked)
            ClubPart.PICTURES -> PicturesAdapter(imageLoader, requireNotNull(cells), getPresenter()::onPictureClicked)
            //a character has only a name
            else -> PosterGridAdapter(imageLoader, requireNotNull(cells), posters.look, hasLine = part != ClubPart.CHARACTERS,
                    callback = getPresenter()::onContentClicked)
        }
    }

    override val adapter: BasePaginationAdapter
        get() = listAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        screenToolbar?.apply {
            addBackButton { getPresenter().onBackPressed() }
            setTitle(navigationData.part.nameRes)
            subtitle = navigationData.clubName
            inflateMenu(R.menu.menu_browser)
            showMenuIcons()
            setOnMenuItemClickListener {
                if (it.itemId == R.id.item_open_in_browser) getPresenter().onOpenSite()
                true
            }
        }

        defaultList.refreshLayout.setBackgroundColor(view.context.colorAttr(R.attr.colorSurface))
        with(defaultList.recyclerView) {
            adapter = this@ClubListFragment.adapter
            clipToPadding = false
            addOnScrollListener(nextPageListener)
            //the toolbar stays, as on the club's page
            isNestedScrollingEnabled = false
        }
        val cells = cells
        if (cells != null) showCells(cells) else showRows()

        screenErrorView?.setText(R.string.common_error_message)
    }

    private fun showRows() = with(defaultList.recyclerView) {
        layoutManager = LinearLayoutManager(context)
        //with the row's own 12 dp the first picture stands 16 dp under the toolbar, as far as from the side
        setPadding(0, dp(4), 0, dp(4))
    }

    private fun showCells(cells: GridCells) = with(defaultList.recyclerView) {
        layoutManager = GridLayoutManager(context, cells.columns).apply {
            spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                init {
                    //a club can have hundreds of pictures, and a cell's column is counted from the first one
                    isSpanIndexCacheEnabled = true
                }

                override fun getSpanSize(position: Int): Int = if (listAdapter.isEndRowAt(position)) cells.columns else 1
            }
        }
        //every cell has half of the gap around it, and the list's padding is the rest of the sides: so all are of one width
        val halfGap = dp(cells.gapDp) / 2
        val sides = dp(cells.sidesDp) - halfGap
        addItemDecoration(GridItemDecorator(dp(cells.gapDp), halfGap, fullWidth = listAdapter::isEndRowAt))
        setPadding(sides, sides, sides, sides)
    }

    ///////////////////////////////////////////////////////////////////////////
    // GETTERS
    ///////////////////////////////////////////////////////////////////////////

    override fun getPresenter(): ClubListPresenter = listPresenter

    override fun getFragmentLayout(): Int = R.layout.fragment_default_list
}
