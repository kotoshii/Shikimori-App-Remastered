package com.gnoemes.shikimori.entity.common.data.graphql

import com.gnoemes.shikimori.entity.common.domain.AgeRating
import com.google.gson.annotations.SerializedName

/** What the rest api's short answers about titles lack: `{animes(ids:"…",limit:30,censored:true){id rating genres{…}}}`. */
data class AnimeFactsQueryResponse(
        @field:SerializedName("data") val data: AnimeFactsQueryData?
)

data class AnimeFactsQueryData(
        @field:SerializedName("animes") val animes: List<AnimeFactsResponse>?
)

data class AnimeFactsResponse(
        @field:SerializedName("id") val id: Long,
        @field:SerializedName("rating") val rating: AgeRating?,
        @field:SerializedName("genres") val genres: List<GenreResponseV2>?
)
