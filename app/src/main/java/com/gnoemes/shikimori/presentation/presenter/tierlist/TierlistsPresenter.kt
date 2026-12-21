package com.gnoemes.shikimori.presentation.presenter.tierlist

import android.util.Log
import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.domain.search.SearchQueryBuilder
import com.gnoemes.shikimori.domain.search.filter.FilterInteractor
import com.gnoemes.shikimori.domain.tierlist.TierlistInteractor
import com.gnoemes.shikimori.domain.user.UserInteractor
import com.gnoemes.shikimori.entity.common.domain.FilterItem
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.Screens
import com.gnoemes.shikimori.entity.common.domain.SearchConstants
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.SkeletonItem
import com.gnoemes.shikimori.entity.common.presentation.richtext.LinkTarget
import com.gnoemes.shikimori.entity.forum.domain.ForumType
import com.gnoemes.shikimori.entity.search.domain.FilterType
import com.gnoemes.shikimori.entity.search.presentation.FilterCategory
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistNavigationData
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardSkeleton
import com.gnoemes.shikimori.entity.topic.presentation.TopicCardViewModel
import com.gnoemes.shikimori.entity.topic.presentation.TopicSiteFormRow
import com.gnoemes.shikimori.presentation.presenter.base.SitePaginationPresenter
import com.gnoemes.shikimori.presentation.presenter.common.TypedSearch
import com.gnoemes.shikimori.presentation.presenter.topic.converter.TopicViewModelConverter
import com.gnoemes.shikimori.presentation.view.tierlist.list.TierlistsView
import com.gnoemes.shikimori.utils.appendHostIfNeed
import com.gnoemes.shikimori.utils.siteForm
import com.gnoemes.shikimori.utils.toUri
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.functions.BiFunction
import io.reactivex.schedulers.Schedulers
import javax.inject.Inject

/**
 * The site's own list of all tierlists, with a search by name, sorts and filters. «Форум» → «Тирлисты» is another list: the
 * api's topics of them (`TopicListPresenter`).
 */
@InjectViewState
class TierlistsPresenter @Inject constructor(
        private val interactor: TierlistInteractor,
        private val filterInteractor: FilterInteractor,
        private val queryBuilder: SearchQueryBuilder,
        private val userInteractor: UserInteractor,
        private val converter: TopicViewModelConverter
) : SitePaginationPresenter<TopicCardViewModel, TierlistsView>() {

    //the filter sheet's, the sort too when it is not the default one
    private var filters = HashMap<String, MutableList<FilterItem>>()

    private val typedSearch = TypedSearch(loadSlot(), { viewState.showQuery(it) }, ::loadAnotherList)

    //the filter sheet's lists, read ahead, so the sheet opens with them
    private var sheetCategories: List<FilterCategory>? = null
    private var sheetSorts: List<FilterItem>? = null
    private val sheetLoad = loadSlot()

    //whether the list on screen was loaded for a guest; null before the first load
    private var loadedForGuest: Boolean? = null

    //the site does not know the user, who is signed in to the app: its list is a guest's then
    private var isSiteLoginOld = false
    private var isSiteLoginClosed = false
    private val siteLoginLoad = loadSlot()

    //what a card opens, by its id
    private val pages = HashMap<Long, TierlistNavigationData>()

    private val isGuest: Boolean
        get() = !userInteractor.isSignedIn()

    private val query: Map<String, String>
        get() = queryBuilder.createTierlistsQuery(filters) + listOfNotNull(typedSearch.query?.let { SearchConstants.SEARCH to it })

    override val firstLoadRows: List<SkeletonItem>
        get() = List(FIRST_LOAD_CARDS) { TopicCardSkeleton(it, hasPicture = false) }

    /** The site lets only a signed-in user fill in its form. A search has nothing to do with a new tierlist. */
    override val headerRows: List<Any>
        get() =
            if (isGuest || typedSearch.query != null) emptyList()
            else listOfNotNull(ForumType.TIERLISTS.siteForm?.let { TopicSiteFormRow(it.name) })

    ///////////////////////////////////////////////////////////////////////////
    // LOADING
    ///////////////////////////////////////////////////////////////////////////

    override fun initData() {
        typedSearch.reset()
        super.initData()
        readFilterSheetAhead()
        checkSiteLogin()
    }

    //not the whole start: it would drop the search
    override fun onRetry() {
        loadData()
        checkSiteLogin()
    }

    override fun onRefresh() {
        if (loadedForGuest != isGuest) {
            loadForAnotherUser()
            return
        }
        super.onRefresh()
        checkSiteLogin()
    }

    override fun loadData() {
        loadedForGuest = isGuest
        super.loadData()
    }

    //the user signed in or out meanwhile: the 18+ ones, «Заполнен» and the site's form are for a signed-in user
    override fun onViewReattached() {
        when {
            loadedForGuest == null -> Unit
            loadedForGuest != isGuest -> loadForAnotherUser()
            //maybe back from the sign-in, this screen's or the one of a tierlist's page
            isSiteLoginOld -> checkSiteLogin()
        }
    }

    private fun loadForAnotherUser() {
        if (isGuest) dropFilledFilter()
        readFilterSheetAhead()
        loadAnotherList()
        checkSiteLogin()
    }

    /**
     * The site answers a user whose login there has ended as it does a guest, and the list has nothing to tell it by: so the
     * site is asked whom it knows. A question that failed changes nothing.
     */
    private fun checkSiteLogin() {
        if (isGuest) {
            siteLoginLoad.cancel()
            isSiteLoginOld = false
            showSiteLogin()
            return
        }
        siteLoginLoad.start {
            userInteractor.isSignedInOnSite()
                    .subscribe(this::onSiteLoginRead) { Log.w(TAG, "the login on the site is not known", it) }
        }
    }

    private fun onSiteLoginRead(isSignedIn: Boolean) {
        val wasOld = isSiteLoginOld
        isSiteLoginOld = !isSignedIn
        showSiteLogin()
        when {
            isSignedIn && wasOld -> loadAnotherList()
            //the site ignores it now, so the whole list would look like the filled ones
            !isSignedIn && FilterType.TIERLIST_FILLED.value in filters -> {
                dropFilledFilter()
                loadAnotherList()
            }
        }
    }

    private fun showSiteLogin() = viewState.showSiteLogin(isSiteLoginOld && !isSiteLoginClosed)

    fun onSiteLoginClosed() {
        isSiteLoginClosed = true
        showSiteLogin()
    }

    //the cards' posters are read from HTML: off the main thread
    override fun loadPage(page: Int): Single<Page<TopicCardViewModel>> =
            interactor.getTierlists(query, page)
                    .observeOn(Schedulers.computation())
                    .map { tierlists ->
                        val cards = tierlists.map(converter::convertTierlists)
                        cards to cards.items.associate { it.id to TierlistNavigationData(it.id, it.author.id, it.isCensored) }
                    }
                    .observeOn(AndroidSchedulers.mainThread())
                    .doOnSuccess { (_, opened) -> pages += opened }
                    .map { (cards, _) -> cards }

    /** For another search, sort or filter: from the top. */
    private fun loadAnotherList() {
        viewState.showSearchBar()
        loadAnew()
    }

    ///////////////////////////////////////////////////////////////////////////
    // SEARCH AND FILTERS
    ///////////////////////////////////////////////////////////////////////////

    fun onQuerySearch(query: String?) = typedSearch.onSubmitted(query)

    fun onQueryTextChanged(text: String) = typedSearch.onTextChanged(text)

    //«Применить» searches the field's text, and the site then orders by match: the sort will not apply
    fun onFilterClicked() {
        val categories = sheetCategories?.filter { it.filterType != FilterType.TIERLIST_FILLED || !isSiteLoginOld }
        viewState.showFilter(filters, categories, sheetSorts, typedSearch.hasText)
    }

    fun onFilterSelected(appliedFilters: HashMap<String, MutableList<FilterItem>>) {
        filters = appliedFilters
        typedSearch.takeFieldText()
        showFilterIcon()
        loadAnotherList()
    }

    private fun showFilterIcon() = viewState.updateFilterIcon(filters.isEmpty())

    private fun dropFilledFilter() {
        filters.remove(FilterType.TIERLIST_FILLED.value)
        showFilterIcon()
    }

    private fun readFilterSheetAhead() {
        sheetCategories = null
        sheetSorts = null
        sheetLoad.start {
            Single.zip(filterInteractor.getFilters(Type.TIERLIST), filterInteractor.getSortFilters(Type.TIERLIST),
                    BiFunction { categories: List<FilterCategory>, sorts: List<FilterItem> -> categories to sorts })
                    .subscribe({ (categories, sorts) ->
                        sheetCategories = categories
                        sheetSorts = sorts
                    }, { Log.w(TAG, "the filter lists were not read ahead", it) })
        }
    }

    ///////////////////////////////////////////////////////////////////////////
    // TAPS
    ///////////////////////////////////////////////////////////////////////////

    /** A card is a topic's (`TopicCardViewModel`), but its id is the tierlist's. */
    override fun onTopicClicked(id: Long) = router.navigateTo(Screens.TIERLIST, pages[id] ?: TierlistNavigationData(id))

    fun onAuthorClicked(nickname: String) = onLinkClicked(LinkTarget.UserByNickname(nickname))

    fun onSiteFormClicked() {
        ForumType.TIERLISTS.siteForm?.let { openSiteForm(it, userInteractor, ::loadForAnotherUser) }
    }

    /** The same list on the site: its page takes the same query. */
    fun onOpenSite() {
        val page = "/tierlists".appendHostIfNeed().toUri().buildUpon()
        query.forEach { (name, value) -> page.appendQueryParameter(name, value) }
        onOpenWeb(page.toString())
    }

    private companion object {
        const val TAG = "Tierlists"
        const val FIRST_LOAD_CARDS = 5
    }
}
