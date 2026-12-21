package com.gnoemes.shikimori.domain.search

import com.gnoemes.shikimori.entity.common.domain.FilterItem
import io.reactivex.Single

interface SearchQueryBuilder {

    fun createQueryFromFilters(filters: Map<String, MutableList<FilterItem>>?, page: Int?, limit: Int?): Single<Map<String, String>>

    /** An anime, manga or ranobe list: [createQueryFromFilters], sorted by the default when no sort is chosen. */
    fun createTitleListQuery(filters: Map<String, MutableList<FilterItem>>?, page: Int, limit: Int): Single<Map<String, String>>

    /**
     * The site's list of tierlists, for the request and for the address of its page alike: the filters alone, as the site has
     * neither a page size nor the app's 18+ choice there.
     */
    fun createTierlistsQuery(filters: Map<String, MutableList<FilterItem>>): Map<String, String>

    fun createQueryFromIds(ids: MutableCollection<Long>): Single<Map<String, String>>
}