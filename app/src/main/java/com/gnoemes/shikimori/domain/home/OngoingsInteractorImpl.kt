package com.gnoemes.shikimori.domain.home

import com.gnoemes.shikimori.data.repository.search.SearchRepository
import com.gnoemes.shikimori.domain.search.SearchQueryBuilder
import com.gnoemes.shikimori.entity.anime.domain.Anime
import com.gnoemes.shikimori.entity.anime.domain.AnimeType
import com.gnoemes.shikimori.entity.common.domain.FilterItem
import com.gnoemes.shikimori.entity.common.domain.SeasonYear
import com.gnoemes.shikimori.entity.common.domain.Status
import com.gnoemes.shikimori.entity.search.domain.FilterType
import com.gnoemes.shikimori.utils.applyErrorHandlerAndSchedulers
import io.reactivex.Single
import org.joda.time.DateTime
import javax.inject.Inject

/**
 * As the site's home page picks them: at random out of the best ranked TV series that air now and started this season or
 * the one before it. So One Piece is never there, and the catalog's «Онгоинги» is another list.
 */
class OngoingsInteractorImpl @Inject constructor(
        private val repository: SearchRepository,
        private val queryBuilder: SearchQueryBuilder
) : OngoingsInteractor {

    //the query builder sorts by rank and adds the 18+ choice
    override fun getRandom(): Single<List<Anime>> =
            queryBuilder.createTitleListQuery(poolFilters(DateTime.now()), page = 1, limit = POOL_SIZE)
                    .flatMap { repository.getAnimeList(it) }
                    .map { pool -> pool.withIndex().shuffled().take(COUNT).sortedBy { it.index }.map { it.value } }
                    .applyErrorHandlerAndSchedulers()

    private fun poolFilters(now: DateTime): Map<String, MutableList<FilterItem>> = listOf(
            FilterItem(FilterType.STATUS.value, Status.ONGOING.status, null),
            FilterItem(FilterType.KIND.value, AnimeType.TV.type, null),
            FilterItem(FilterType.SEASON.value, SeasonYear.byMonth(now).value, null),
            FilterItem(FilterType.SEASON.value, SeasonYear.byMonth(now.minusMonths(3)).value, null)
    ).groupByTo(mutableMapOf()) { it.action }

    private companion object {
        const val POOL_SIZE = 24
        const val COUNT = 8
    }
}
