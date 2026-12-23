package com.gnoemes.shikimori.presentation.presenter.link

import com.arellomobile.mvp.InjectViewState
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.data.local.preference.secondTitleName
import com.gnoemes.shikimori.data.local.preference.titleName
import com.gnoemes.shikimori.domain.search.SearchInteractor
import com.gnoemes.shikimori.entity.anime.domain.Anime
import com.gnoemes.shikimori.entity.common.domain.FilterItem
import com.gnoemes.shikimori.entity.common.domain.SearchConstants
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.presentation.BlockErrorRow
import com.gnoemes.shikimori.entity.common.presentation.LinkRow
import com.gnoemes.shikimori.entity.common.presentation.LinkSheetState
import com.gnoemes.shikimori.entity.common.presentation.LinkSkeletonRow
import com.gnoemes.shikimori.entity.manga.domain.Manga
import com.gnoemes.shikimori.presentation.presenter.base.BaseNetworkPresenter
import com.gnoemes.shikimori.presentation.presenter.common.TypedSearch
import com.gnoemes.shikimori.presentation.presenter.common.converter.TitleTextConverter
import com.gnoemes.shikimori.presentation.view.link.LinkSheetView
import io.reactivex.Single
import org.joda.time.DateTime
import javax.inject.Inject

/**
 * The link sheet (S9 §3.8): finds a title, a character or a person by its name. One is picked with a tap; for a grid
 * ([isGrid]) several of one kind are ticked, and «Вставить» gives them in the order they were ticked.
 */
@InjectViewState
class LinkSheetPresenter @Inject constructor(
        private val interactor: SearchInteractor,
        private val settings: SettingsSource,
        private val titleTexts: TitleTextConverter,
        private val lastType: LastLinkType
) : BaseNetworkPresenter<LinkSheetView>() {

    var isGrid = false

    /** The sheet as it was before Android closed the app in the background. */
    var restored: LinkSheetState? = null

    private var type = Type.ANIME
    private var text = ""
    private val typedSearch = TypedSearch(loadSlot(), ::showQuery, ::load, delayMs = PAUSE_MILLIS)
    private val results = loadSlot()

    //what the list shows, without the marks of the picked ones
    private var rows = emptyList<LinkRow>()

    //of each kind apart: a grid holds one kind, and another kind's picks wait for the user to come back to it
    private val picked = HashMap<Type, LinkedHashMap<Long, LinkRow>>()
    private val picks: LinkedHashMap<Long, LinkRow>
        get() = picked.getOrPut(type) { LinkedHashMap() }

    override fun initData() {
        typedSearch.reset()
        type = restored?.type ?: lastType.type
        restored?.picked?.forEach { row -> picked.getOrPut(row.type) { LinkedHashMap() }[row.id] = row }
        restored?.text?.let { typedSearch.onTextChanged(it) }
        restored = null
        viewState.showType(type)
        searchFieldText()
    }

    fun state() = LinkSheetState(type, text, picked.values.flatMap { it.values })

    fun onTypeClicked(type: Type) {
        if (type == this.type) return
        this.type = type
        lastType.type = type
        viewState.showType(type)
        searchFieldText()
    }

    fun onQueryChanged(text: String) = typedSearch.onTextChanged(text)

    /** The keyboard's search key. */
    fun onQuerySubmitted() = searchFieldText()

    override fun onRetry() = load()

    fun onRowClicked(row: LinkRow) {
        if (!isGrid) {
            viewState.answerEntry(row)
            return
        }
        if (picks.remove(row.id) == null) picks[row.id] = row
        showRows()
    }

    fun onInsertClicked() {
        if (picks.isNotEmpty()) viewState.answerEntries(type, picks.keys.toList())
    }

    private fun showQuery(text: String) {
        this.text = text
        viewState.showQuery(text)
    }

    private fun searchFieldText() {
        typedSearch.takeFieldText()
        load()
    }

    //with nothing to search for, a grid shows what is ticked, so that a pick made in an earlier search can be taken back
    private fun load() {
        results.cancel()
        val query = typedSearch.query?.trim()
        if (query.isNullOrEmpty()) {
            rows = if (isGrid) picks.values.toList() else emptyList()
            showRows()
            return
        }
        rows = emptyList()
        viewState.showRows(List(SKELETON_ROWS) { LinkSkeletonRow }, isEmpty = false)
        viewState.setCanInsert(picks.isNotEmpty())
        results.start {
            search(query).subscribe({
                rows = it
                showRows(isEmpty = it.isEmpty())
            }, {
                viewState.showRows(listOf(BlockErrorRow(type, R.string.link_sheet_failed)), isEmpty = false)
                showErrorText(it)
            })
        }
    }

    private fun showRows(isEmpty: Boolean = false) {
        viewState.showRows(if (isGrid) rows.map { it.copy(isPicked = it.id in picks) } else rows, isEmpty)
        viewState.setCanInsert(picks.isNotEmpty())
    }

    private fun search(query: String): Single<List<LinkRow>> {
        val filters = hashMapOf(SearchConstants.SEARCH to mutableListOf(FilterItem(SearchConstants.SEARCH, query, null)))
        return when (type) {
            Type.ANIME -> interactor.loadAnimeListWithFilters(filters, FIRST_PAGE).map { page -> page.items.map(::row) }
            Type.MANGA, Type.RANOBE -> interactor.loadMangaListWithFilters(filters, type, FIRST_PAGE).map { page -> page.items.map(::row) }
            Type.CHARACTER -> interactor.loadCharacterListWithFilters(filters)
                    .map { list -> list.map { row(it.id, it.name, it.nameRu, it.image.original) } }
            else -> interactor.loadPersonListWithFilters(filters)
                    .map { list -> list.map { row(it.id, it.name, it.nameRu, it.image.original) } }
        }
    }

    private fun row(anime: Anime) = LinkRow(type, anime.id, settings.titleName(anime.name, anime.nameRu),
            titleLine(titleTexts.typeLabel(anime.type), anime.dateAired), anime.image.original)

    private fun row(manga: Manga) = LinkRow(type, manga.id, settings.titleName(manga.name, manga.nameRu),
            titleLine(titleTexts.typeLabel(manga.type), manga.dateAired), manga.image.original)

    private fun row(id: Long, name: String, nameRu: String?, posterUrl: String?): LinkRow {
        val shown = settings.titleName(name, nameRu)
        return LinkRow(type, id, shown, settings.secondTitleName(name, nameRu).takeIf { it != shown }, posterUrl)
    }

    //«TV Сериал · 1995»
    private fun titleLine(kind: String?, aired: DateTime?): String? =
            listOfNotNull(kind, aired?.year?.toString()).joinToString(" · ").takeIf { it.isNotEmpty() }

    override fun onBackPressed() = viewState.onBackPressed()

    private companion object {
        const val FIRST_PAGE = 1
        const val SKELETON_ROWS = 4

        //the list is short and near the field: no need of the catalog's longer wait (S9 §3.8)
        const val PAUSE_MILLIS = 300L
    }
}
