package com.gnoemes.shikimori.entity.topic.domain

import com.gnoemes.shikimori.entity.anime.domain.Anime
import com.gnoemes.shikimori.entity.common.domain.AgeRating
import com.gnoemes.shikimori.entity.common.domain.GenreV2
import com.google.gson.annotations.SerializedName
import org.joda.time.DateTime

//saved on the device as JSON (HomeCopyStore): fixed names (BUGS #21)
/** What happened to a title: it was announced, has started or has ended, or a new [episode] came out ([event]). */
data class AnimeUpdate(
        @field:SerializedName("id") val id: Long,
        @field:SerializedName("anime") val anime: Anime,
        @field:SerializedName("event") val event: TopicEvent,
        @field:SerializedName("episode") val episode: String?,
        @field:SerializedName("dateCreated") val dateCreated: DateTime,
        @field:SerializedName("rating") val rating: AgeRating,
        @field:SerializedName("genres") val genres: List<GenreV2>
)

/** [nextPage]: the api's page that the next updates are read from; null when there are no more. */
class AnimeUpdates(val items: List<AnimeUpdate>, val nextPage: Int?)
