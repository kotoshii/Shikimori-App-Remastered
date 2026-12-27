package com.gnoemes.shikimori.data.repository.common

import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.data.network.GraphqlApi
import com.gnoemes.shikimori.entity.common.data.graphql.GraphqlRequest
import com.gnoemes.shikimori.entity.common.domain.NamedEntry
import com.gnoemes.shikimori.entity.common.domain.Type
import io.reactivex.Observable
import io.reactivex.Single
import javax.inject.Inject

/** The names and posters of entries that a page knows only by their ids. */
class EntrySource @Inject constructor(
        private val api: GraphqlApi,
        private val settingsSource: SettingsSource
) {

    /** By their ids. One that the api does not know is missing. [withFacts]: an anime's kind, year and studio too. */
    fun getEntries(type: Type, ids: List<Long>, withFacts: Boolean = false): Single<Map<Long, NamedEntry>> = Single.defer {
        val queries = ids.chunked(EntriesQuery.MAX_ENTRIES).map { EntriesQuery(type, it, settingsSource.allowR18Content, withFacts) }
        Observable.fromIterable(queries)
                .concatMapSingle { query -> api.getEntries(GraphqlRequest(query.text)).map { query.read(it.data) } }
                .collectInto(LinkedHashMap<Long, NamedEntry>()) { all, entries -> entries.associateByTo(all) { it.id } }
                .map<Map<Long, NamedEntry>> { it }
    }
}
