package com.gnoemes.shikimori.presentation.presenter.details

import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.data.local.preference.titleName
import com.gnoemes.shikimori.domain.rates.RatesInteractor
import com.gnoemes.shikimori.domain.user.UserInteractor
import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.entity.chronology.ChronologyNavigationData
import com.gnoemes.shikimori.entity.common.domain.*
import com.gnoemes.shikimori.entity.common.presentation.DetailsAction
import com.gnoemes.shikimori.entity.common.presentation.DetailsContentType
import com.gnoemes.shikimori.entity.common.presentation.DetailsDescriptionItem
import com.gnoemes.shikimori.entity.common.presentation.DetailsHeadItem
import com.gnoemes.shikimori.entity.common.presentation.PlaceholderItem
import com.gnoemes.shikimori.entity.main.BottomScreens
import com.gnoemes.shikimori.entity.rates.domain.RateStatus
import com.gnoemes.shikimori.entity.rates.domain.UserRate
import com.gnoemes.shikimori.entity.review.domain.TitleReviewsNavigationData
import com.gnoemes.shikimori.entity.roles.domain.Character
import com.gnoemes.shikimori.entity.roles.domain.Person
import com.gnoemes.shikimori.entity.search.presentation.SearchNavigationData
import com.gnoemes.shikimori.entity.search.presentation.SearchPayload
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.presenter.base.PendingRateChanges
import com.gnoemes.shikimori.presentation.presenter.common.converter.DetailsContentViewModelConverter
import com.gnoemes.shikimori.presentation.presenter.common.provider.CommonResourceProvider
import com.gnoemes.shikimori.presentation.presenter.rates.provider.RateResourceProvider
import com.gnoemes.shikimori.presentation.view.details.BaseDetailsView
import com.gnoemes.shikimori.presentation.presenter.base.appendLightLoadingLogic
import com.gnoemes.shikimori.presentation.presenter.base.appendLoadingLogic
import com.gnoemes.shikimori.utils.applySingleSchedulers
import com.gnoemes.shikimori.utils.clearAndAddAll
import com.gnoemes.shikimori.utils.firstUpperCase
import io.reactivex.Completable
import io.reactivex.Single
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers

/**
 * The anime and the manga page. Everything that reads the title's details waits until they have
 * loaded ([details] is null before that), so a menu tapped early does nothing instead of crashing.
 */
abstract class BaseDetailsPresenter<View : BaseDetailsView, D : TitleDetails>(
        protected val ratesInteractor: RatesInteractor,
        protected val userInteractor: UserInteractor,
        protected val resourceProvider: CommonResourceProvider,
        protected val contentConverter: DetailsContentViewModelConverter,
        private val settingsSource: SettingsSource,
        private val rateResourceProvider: RateResourceProvider
) : BaseNetworkPresenter<View>() {

    var id: Long = Constants.NO_ID

    protected var rateId: Long = Constants.NO_ID

    /** Read when needed, never kept: the app may sign the user out while the page is open (BUGS #70). */
    private val isGuest: Boolean
        get() = !userInteractor.isSignedIn()

    /** The title's details, once loaded. */
    protected var details: D? = null

    //read from the details' HTML with them, off the main thread
    private var description: DetailsDescriptionItem? = null

    //🗑 waits behind «Отменить», as in «Списки» (BUGS #85)
    private val pendingChanges = PendingRateChanges()

    protected val characters = mutableListOf<Character>()

    //the characters search: null while its row is closed, else the text in it. Kept here, not only in
    //the field, so a rebuilt page (a rotation) shows the row as it was (P10-T2 Q16)
    private var characterSearch: String? = null
    protected val creators = mutableListOf<Pair<Person, List<String>>>()

    abstract val type: Type

    protected abstract val detailsConverter: TitleDetailsViewModelConverter<D>

    protected abstract fun fetchDetails(): Single<D>

    abstract val characterFactory: (id: Long) -> Single<Roles>

    abstract val relatedFactory: (id: Long) -> Single<List<Related>>

    abstract val linkFactory: (id: Long) -> Single<List<Link>>

    /** The title's name, by the naming setting; empty before the details have loaded. */
    protected val title: String
        get() = details?.let { settingsSource.titleName(it.name, it.nameRu) }.orEmpty()

    override val galleryName: String
        get() = title

    private inline fun withDetails(action: (D) -> Unit) {
        details?.let(action)
    }

    override fun initData() {
        loadData()
    }

    //a page whose first load failed loads in full: the head alone would land under the error view
    override fun onViewReattached() {
        if (details == null) loadData() else redrawHead()
    }

    /**
     * The page's error view takes the screen only while the page has nothing - its first load and
     * «Повторить». Once the title is shown, an error is a message and the page stays, as it always was:
     * the page had no error view at all, and its first load's failure left the shimmer for good (P7-T5
     * Q166).
     */
    override fun processErrors(throwable: Throwable) {
        if (details != null) showErrorText(throwable) else super.processErrors(throwable)
    }

    //the head again: its rate buttons follow the sign-in as it is now
    private fun redrawHead() {
        loadDetails()
                .subscribe({ viewState.setHeadItem(it) }, this::processErrors)
                .addToDisposables()
    }

    //the description's HTML is read on a background thread: a long one takes a while (P8-T4 plan §3.2)
    private fun loadDetails(): Single<DetailsHeadItem> =
            fetchDetails()
                    .observeOn(Schedulers.computation())
                    .map { it to detailsConverter.convertDescriptionItem(it.descriptionHtml) }
                    .observeOn(AndroidSchedulers.mainThread())
                    .doOnSuccess { (loaded, description) ->
                        details = loaded
                        this.description = description
                        rateId = loaded.userRate?.id ?: Constants.NO_ID
                    }
                    .map { (loaded, _) -> detailsConverter.convertHead(loaded, isGuest) }

    private fun loadContent(showLoading: Boolean = true): Single<DetailsHeadItem> =
            loadDetails()
                    .flatMap {
                        if (showLoading) Single.just(it).appendLoadingLogic(viewState)
                        else Single.just(it)
                    }
                    .doOnSuccess { withDetails { onDetailsLoaded(it) } }

    /** The page's sections, once the details are in; the anime page adds its videos and screenshots. */
    protected open fun onDetailsLoaded(details: D) {
        viewState.setInfoItem(detailsConverter.convertInfo(details, creators))
        viewState.setActionItem(detailsConverter.getActions(details.status))
        description?.let { viewState.setDescriptionItem(it) }
    }

    protected open fun loadData() =
            loadContent()
                    .doOnSuccess { loadCharacters() }
                    .doOnSuccess { loadRelated() }
                    .subscribe({ viewState.setHeadItem(it) }, this::processErrors)
                    .addToDisposables()

    protected open fun loadCharacters() =
            characterFactory.invoke(id)
                    .doOnSuccess { setCreators(it.persons) }
                    .map { it.characters }
                    .doOnSuccess { characters.clearAndAddAll(it) }
                    .map(contentConverter)
                    .subscribe({ viewState.setContentItem(DetailsContentType.CHARACTERS, it) }, this::processErrors)
                    .addToDisposables()

    protected open fun loadRelated() =
            relatedFactory.invoke(id)
                    .map(contentConverter)
                    .subscribe({ viewState.setContentItem(DetailsContentType.RELATED, it) }, this::processErrors)
                    .addToDisposables()

    protected open fun loadLinks() =
            linkFactory.invoke(id)
                    .appendLightLoadingLogic(viewState)
                    .map { links -> links.map { it.copy(name = it.name!!.replace("_", " ").firstUpperCase()!!) } }
                    .subscribe({
                        if (it.isNotEmpty()) viewState.showLinks(it)
                        else router.showSystemMessage(resourceProvider.emptyMessage)
                    }, this::processErrors)
                    .addToDisposables()

    //the creators are rows of the info block, so it is drawn again with them
    private fun setCreators(creators: List<Pair<Person, List<String>>>) {
        this.creators.clearAndAddAll(creators)
        withDetails { viewState.setInfoItem(detailsConverter.convertInfo(it, this.creators)) }
    }

    protected open fun createRate(rate: UserRate?, newStatus: RateStatus? = null) = whenSignedIn {
        ratesInteractor.createRate(id, type, rate ?: UserRate(status = newStatus))
                .updateContentData()
    }

    protected open fun updateRate(rate: UserRate) = whenSignedIn {
        ratesInteractor.updateRate(rate)
                .updateContentData()
    }

    protected open fun changeRateStatus(newStatus: RateStatus) = whenSignedIn {
        ratesInteractor.changeRateStatus(rateId, newStatus)
                .updateContentData()
    }

    //a page drawn before an automatic sign-out still shows its rate buttons: tell the user, and draw
    //the head again without them
    private inline fun whenSignedIn(action: () -> Unit) {
        if (!isGuest) action()
        else {
            router.showSystemMessage(resourceProvider.needAuth)
            redrawHead()
        }
    }

    open fun onUpdateOrCreateRate(rate: UserRate) {
        when (rate.id) {
            Constants.NO_ID -> createRate(rate)
            else -> updateRate(rate)
        }
    }

    //the page shows the entry until the delete is sent; then it reloads, as after any other change -
    //unless the page has closed, when the delete is sent at once and nothing else runs
    open fun onDeleteRate(id: Long) = whenSignedIn {
        pendingChanges.add(id, ratesInteractor.deleteRate(id), this::reloadContent, this::processErrors)
        viewState.showRateMessage(rateResourceProvider.getDeleteRateMessage(type), id)
    }

    private fun reloadContent() {
        loadContent(false)
                .subscribe({ viewState.setHeadItem(it) }, this::processErrors)
                .addToDisposables()
    }

    fun onDeleteCanceled(id: Long) {
        pendingChanges.cancel(id)
    }

    override fun onDestroy() {
        pendingChanges.sendAll()
        super.onDestroy()
    }

    open fun onAction(action: DetailsAction) {
        when (action) {
            is DetailsAction.Links -> onLinks()
            is DetailsAction.Link -> onLink(action.url, action.share)
            is DetailsAction.Chronology -> onChronology()
            is DetailsAction.WatchOnline -> onWatchOnline()
            is DetailsAction.EditRate -> onEditRate()
            is DetailsAction.OpenInBrowser -> onOpenInBrowser()
            is DetailsAction.Video -> onOpenWeb(action.url)
            is DetailsAction.GenreClicked -> onGenreClicked(action.genre)
            is DetailsAction.ChangeRateStatus -> onChangeRateStatus(action.newStatus)
            is DetailsAction.Screenshots -> onScreenshotsClicked(action.pos)
            is DetailsAction.Discussion -> onOpenDiscussion()
            is DetailsAction.Reviews -> onReviewsClicked()
            is DetailsAction.StudioClicked -> onStudioClicked(action.id, action.name)
            is DetailsAction.RateStatusDialog -> onStatusDialog()
            is DetailsAction.Similar -> onSimilarClicked()
            is DetailsAction.Statistic -> onStatisticClicked()
            is DetailsAction.Share -> onShareClicked()
        }
    }

    private fun onLink(url: String, share: Boolean) {
        val screen = if (share) Screens.SHARE else Screens.WEB
        router.navigateTo(screen, url)
    }

    private fun onShareClicked() = withDetails {
        router.navigateTo(Screens.SHARE, it.url)
    }

    private fun onStatisticClicked() = withDetails { details ->
        Single.fromCallable { Pair(detailsConverter.convertScores(details.rateScoresStats), detailsConverter.convertStatuses(details.rateStatusesStats)) }
                .applySingleSchedulers()
                .subscribe({ viewState.showStatistic(title, it.first, it.second) }, this::processErrors)
                .addToDisposables()
    }

    private fun onSimilarClicked() {
        router.navigateTo(Screens.SIMILAR, CommonNavigationData(id, type))
    }

    //with the title's own address, for the franchise page's web link
    private fun onChronology() = withDetails {
        router.navigateTo(Screens.CHRONOLOGY, ChronologyNavigationData(id, type, it.url))
    }

    private fun onLinks() {
        loadLinks()
    }

    open fun onChangeRateStatus(newStatus: RateStatus) {
        when (rateId) {
            Constants.NO_ID -> createRate(null, newStatus)
            else -> changeRateStatus(newStatus)
        }
    }

    //🔍 tapped: the row opens empty, ready to type in
    fun onCharacterSearchOpened() {
        characterSearch = ""
        viewState.showCharacterSearch("")
        viewState.focusCharacterSearch()
    }

    //the row's ✕: closed, every character back
    fun onCharacterSearchClosed() {
        characterSearch = null
        viewState.showCharacterSearch(null)
        showCharacters()
    }

    //the field's text changed. Only while the row is open: after Android killed the app, the rebuilt
    //page's field brings back an old text this new presenter never had, in a row shown closed. The row's
    //command goes again with each new text: sent only on 🔍, a rebuilt page (a rotation) got the row back
    //empty while the list stayed searched (P10-T2 Test 24a)
    open fun onCharacterSearch(newText: String?) {
        val text = newText.orEmpty()
        if (characterSearch == null || text == characterSearch) return
        characterSearch = text
        viewState.showCharacterSearch(text)
        showCharacters()
    }

    //the characters by the search. Nothing before they have come (a title without any shows no search):
    //a restored page's field reports its text at once, and that empty list replaced the loading section
    //(P7-T5 17.5, BUGS #89)
    private fun showCharacters() {
        if (characters.isEmpty()) return
        val text = characterSearch
        if (text.isNullOrBlank()) viewState.setContentItem(DetailsContentType.CHARACTERS, contentConverter.apply(characters))
        else {
            val searchItems: MutableList<Any> = characters.filter { it.name.contains(text, true) || it.nameRu?.contains(text, true) ?: false }.toMutableList()
            if (searchItems.isEmpty()) searchItems.add(PlaceholderItem())
            viewState.setContentItem(DetailsContentType.CHARACTERS, contentConverter.apply(searchItems))
        }
    }

    private fun onGenreClicked(genre: GenreV2) {
        router.navigateTo(BottomScreens.SEARCH, SearchNavigationData(SearchPayload(genre), type))
    }

    private fun onOpenDiscussion() = withDetails { details ->
        details.topicId?.let { onTopicClicked(it) }
                ?: router.showSystemMessage(resourceProvider.topicNotFound)
    }

    private fun onReviewsClicked() = withDetails {
        router.navigateTo(Screens.TITLE_REVIEWS, TitleReviewsNavigationData(type, id, title, it.url))
    }

    private fun onOpenInBrowser() = withDetails {
        onOpenWeb(it.url)
    }

    //the sheet reads the entry itself, as shikimori has it now: the page can be older - an entry added
    //since (by «Автоматическое добавление», on the site) was overwritten with the empty sheet's zeros
    //(BUGS #83, #84)
    private fun onEditRate() = withDetails {
        viewState.showRateDialog(title, id, type)
    }

    private fun onStatusDialog() = withDetails {
        viewState.showStatusDialog(id, title, it.userRate?.status, type == Type.ANIME)
    }

    /** Only the anime page has screenshots. */
    protected open fun onScreenshotsClicked(pos: Int) {
    }

    /** Only the anime page can be watched. */
    protected open fun onWatchOnline() {
    }

    protected open fun Completable.updateContentData() {
        andThen(loadContent(false))
                .doOnSuccess { viewState.setHeadItem(it) }
                .subscribe({ }, this@BaseDetailsPresenter::processErrors)
                .addToDisposables()
    }
}
