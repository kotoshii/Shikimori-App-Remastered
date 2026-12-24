package com.gnoemes.shikimori.entity.home.domain

import com.gnoemes.shikimori.entity.anime.domain.Anime
import com.gnoemes.shikimori.entity.topic.domain.AnimeUpdate
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.google.gson.annotations.SerializedName

/**
 * What a block of «Главная» shows, as the api told it. Its rows are made of this each time the page shows: they say
 * «2 часа назад», and the titles' names follow the setting.
 */
sealed class HomeContent {

    //all four are saved on the device as JSON (HomeCopyStore): fixed names (BUGS #21)
    data class Titles(@field:SerializedName("items") val items: List<Anime>) : HomeContent()

    data class Topics(@field:SerializedName("items") val items: List<Topic>) : HomeContent()

    data class Updates(
            @field:SerializedName("items") val items: List<AnimeUpdate>,
            /** The setting it was loaded with. */
            @field:SerializedName("with_episodes") val withEpisodes: Boolean
    ) : HomeContent()

    /** [last] is null when the user's history has no title. */
    data class Activity(@field:SerializedName("last") val last: LastActivity?) : HomeContent()
}
