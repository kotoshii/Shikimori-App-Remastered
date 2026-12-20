package com.gnoemes.shikimori.data.repository.topic

import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.data.network.GraphqlApi
import com.gnoemes.shikimori.data.network.TopicApi
import com.gnoemes.shikimori.data.repository.common.AnimeResponseConverter
import com.gnoemes.shikimori.entity.common.data.graphql.AnimeFactsResponse
import com.gnoemes.shikimori.entity.common.data.graphql.GraphqlRequest
import com.gnoemes.shikimori.entity.common.domain.AgeRating
import com.gnoemes.shikimori.entity.common.domain.GenreV2
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.topic.data.AnimeUpdateResponse
import com.gnoemes.shikimori.entity.topic.domain.AnimeUpdate
import com.gnoemes.shikimori.entity.topic.domain.TopicEvent
import io.reactivex.Single
import javax.inject.Inject

class AnimeUpdateRepositoryImpl @Inject constructor(
        private val topicApi: TopicApi,
        private val graphqlApi: GraphqlApi,
        private val animeConverter: AnimeResponseConverter,
        private val settingsSource: SettingsSource
) : AnimeUpdateRepository {

    override fun getPage(page: Int): Single<Page<AnimeUpdate>> =
            topicApi.getUpdates(page, PAGE_SIZE)
                    .map { Page.withExtraRow(it, PAGE_SIZE) }
                    .flatMap { loaded ->
                        addFacts(loaded.items.filter(this::isShown)).map { Page(it, loaded.isLast) }
                    }

    //the rest are the titles' own topics, which have no event. Manga and ranobe have only those, and their ids are other
    //titles among anime
    private fun isShown(row: AnimeUpdateResponse): Boolean {
        val isWanted = row.event in STATUS_CHANGES || row.event == TopicEvent.EPISODE && settingsSource.homeSettings.showEpisodes
        return isWanted && row.linked?.url?.startsWith("/animes/") == true
    }

    //the rows have no rating and no genres, and do not say which titles are 18+: those are missing in this answer when the
    //app does not show them, and their rows go too
    private fun addFacts(rows: List<AnimeUpdateResponse>): Single<List<AnimeUpdate>> {
        if (rows.isEmpty()) return Single.just(emptyList())

        val ids = rows.mapNotNull { it.linked?.id }.distinct()
        val censored = !settingsSource.allowR18Content
        //the limit is 2 without one
        val query = "{animes(ids:\"${ids.joinToString(",")}\",limit:${ids.size},censored:$censored){id rating genres{id name russian kind}}}"
        return graphqlApi.getAnimeFacts(GraphqlRequest(query)).map { response ->
            //an answer with errors has no data
            val facts = checkNotNull(response.data?.animes) { "no titles in the answer" }.associateBy { it.id }
            rows.mapNotNull { row -> facts[row.linked?.id]?.let { convert(row, it) } }
        }
    }

    private fun convert(row: AnimeUpdateResponse, facts: AnimeFactsResponse): AnimeUpdate? =
            animeConverter.convertResponse(row.linked)?.let { anime ->
                AnimeUpdate(
                        row.id,
                        anime,
                        row.event,
                        row.episode,
                        row.dateCreated,
                        facts.rating ?: AgeRating.NONE,
                        facts.genres.orEmpty().mapNotNull { GenreV2.of(it.id, it.name, it.russian, it.kind) }.sortedBy { it.kind }
                )
            }

    private companion object {
        //the most the api gives
        const val PAGE_SIZE = 30

        val STATUS_CHANGES = setOf(TopicEvent.ANONS, TopicEvent.ONGOING, TopicEvent.RELEASED)
    }
}
