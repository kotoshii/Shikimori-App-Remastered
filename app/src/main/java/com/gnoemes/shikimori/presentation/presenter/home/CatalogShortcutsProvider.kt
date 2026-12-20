package com.gnoemes.shikimori.presentation.presenter.home

import android.content.Context
import androidx.annotation.StringRes
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.common.domain.FilterItem
import com.gnoemes.shikimori.entity.common.domain.SeasonYear
import com.gnoemes.shikimori.entity.common.domain.Status
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.home.presentation.CatalogShortcutsRow
import com.gnoemes.shikimori.entity.home.presentation.CatalogShortcutsRow.Line
import com.gnoemes.shikimori.entity.home.presentation.CatalogShortcutsRow.Shortcut
import com.gnoemes.shikimori.entity.manga.domain.MangaType
import com.gnoemes.shikimori.entity.search.domain.FilterType
import com.gnoemes.shikimori.utils.date.DateTimeConverter
import com.gnoemes.shikimori.utils.labelRes
import org.joda.time.DateTime
import javax.inject.Inject

/**
 * The homepage's shortcuts into the catalog, as the site's home page has them. Each one's filter is the filter
 * sheet's own (`FilterSourceImpl`), so the sheet shows it as chosen.
 */
class CatalogShortcutsProvider @Inject constructor(
        private val context: Context,
        private val dateTimeConverter: DateTimeConverter
) {

    /** The catalog's «Онгоинги» of anime. */
    val ongoings: FilterItem
        get() = statusFilter(Status.ONGOING, isAnime = true)

    fun getRow(now: DateTime) = CatalogShortcutsRow(listOf(
            Line(Type.ANIME, R.string.common_anime, R.color.catalog_anime,
                    listOf(status(Status.ONGOING, R.string.home_catalog_ongoings, isAnime = true)) +
                            SeasonYear.offeredOn(now).map { season(it) } +
                            status(Status.ANONS, R.string.home_catalog_anonses, isAnime = true) +
                            year(now.year) +
                            year(now.year - 1)),
            Line(Type.MANGA, R.string.common_manga, R.color.catalog_manga,
                    listOf(MangaType.MANGA, MangaType.MANHWA, MangaType.MANHUA, MangaType.ONE_SHOT, MangaType.DOUJIN)
                            .mapNotNull { kind(it) }),
            Line(Type.RANOBE, R.string.common_ranobe, R.color.catalog_ranobe,
                    listOf(status(Status.ONGOING, R.string.home_catalog_ongoings, isAnime = false)))
    ))

    private fun status(status: Status, @StringRes text: Int, isAnime: Boolean) =
            Shortcut(context.getString(text), statusFilter(status, isAnime))

    private fun statusFilter(status: Status, isAnime: Boolean) =
            FilterItem(FilterType.STATUS.value, status.status, context.getString(status.labelRes(isAnime)))

    private fun season(season: SeasonYear): Shortcut {
        val name = dateTimeConverter.convertSeasonToString(season)
        return Shortcut(name, FilterItem(FilterType.SEASON.value, season.value, name))
    }

    private fun year(year: Int) =
            Shortcut(context.getString(R.string.home_catalog_year, year), FilterItem(FilterType.SEASON.value, "$year", "$year"))

    private fun kind(kind: MangaType): Shortcut? = kind.labelRes?.let {
        val name = context.getString(it)
        Shortcut(name, FilterItem(FilterType.KIND.value, kind.type, name))
    }
}
