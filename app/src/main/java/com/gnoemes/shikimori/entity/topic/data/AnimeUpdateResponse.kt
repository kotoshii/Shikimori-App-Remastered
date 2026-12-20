package com.gnoemes.shikimori.entity.topic.data

import com.gnoemes.shikimori.entity.anime.data.AnimeResponse
import com.gnoemes.shikimori.entity.topic.domain.TopicEvent
import com.google.gson.annotations.SerializedName
import org.joda.time.DateTime

/** A row of the titles' updates: what happened to the title, with no text, author or comments, unlike a [TopicResponse]. */
data class AnimeUpdateResponse(
        @field:SerializedName("id") val id: Long,
        @field:SerializedName("linked") val linked: AnimeResponse?,
        @field:SerializedName("created_at") val dateCreated: DateTime,
        @field:SerializedName("event") private val _event: TopicEvent?,
        //the number of the new episode
        @field:SerializedName("episode") val episode: String?
) {
    //no event, or one the app does not know
    val event: TopicEvent
        get() = _event ?: TopicEvent.NONE
}
