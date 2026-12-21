package com.gnoemes.shikimori.domain.search.filter

import com.gnoemes.shikimori.entity.common.domain.FilterItem
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.search.domain.FilterType
import com.gnoemes.shikimori.entity.search.presentation.FilterCategory
import io.reactivex.Single

interface FilterInteractor {
    fun getAnimeFilters(): Single<List<FilterCategory>>
    fun getMangaFilters(): Single<List<FilterCategory>>
    fun getRanobeFilters(): Single<List<FilterCategory>>
    fun getTierlistFilters(): Single<List<FilterCategory>>

    fun getAnimeSortFilters() : Single<List<FilterItem>>
    fun getMangaSortFilters() : Single<List<FilterItem>>
    fun getTierlistSortFilters(): Single<List<FilterItem>>

    /** The filter categories of [type]: anime, manga, ranobe and tierlists each have their own. */
    fun getFilters(type: Type): Single<List<FilterCategory>>

    /** The sorts of [type], the default one first. */
    fun getSortFilters(type: Type): Single<List<FilterItem>>

    /** The studios ([FilterType.STUDIO]) or publishers ([FilterType.PUBLISHER]) to pick from, by name. */
    fun getCompanies(filter: FilterType): Single<List<FilterItem>>

    /** The same list when it is kept in memory already, else null: read at once, on the calling thread. */
    fun getKeptCompanies(filter: FilterType): List<FilterItem>?
}