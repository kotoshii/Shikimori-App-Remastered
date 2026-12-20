package com.gnoemes.shikimori.entity.topic.domain

import com.gnoemes.shikimori.entity.anime.domain.Anime
import com.gnoemes.shikimori.entity.common.domain.AgeRating
import com.gnoemes.shikimori.entity.common.domain.GenreV2
import org.joda.time.DateTime

/** What happened to a title: it was announced, has started or has ended ([event]). */
data class AnimeUpdate(
        val id: Long,
        val anime: Anime,
        val event: TopicEvent,
        val dateCreated: DateTime,
        val rating: AgeRating,
        val genres: List<GenreV2>
)

/** [nextPage]: the api's page that the next updates are read from; null when there are no more. */
class AnimeUpdates(val items: List<AnimeUpdate>, val nextPage: Int?)
