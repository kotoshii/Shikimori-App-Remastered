package com.gnoemes.shikimori.entity.anime.domain

import com.gnoemes.shikimori.entity.common.domain.Image
import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.gnoemes.shikimori.entity.common.domain.Status
import com.gnoemes.shikimori.entity.common.domain.Type
import com.google.gson.annotations.SerializedName
import org.joda.time.DateTime

//saved on the device as JSON (HomeCopyStore): fixed names (BUGS #21)
data class Anime(
        @field:SerializedName("id") val id: Long,
        @field:SerializedName("name") val name: String,
        @field:SerializedName("nameRu") val nameRu: String?,
        @field:SerializedName("image") val image: Image,
        @field:SerializedName("url") val url: String,
        @field:SerializedName("type") val type: AnimeType,
        @field:SerializedName("score") val score: Double?,
        @field:SerializedName("status") val status: Status,
        @field:SerializedName("episodes") val episodes: Int,
        @field:SerializedName("episodesAired") val episodesAired: Int,
        @field:SerializedName("dateAired") val dateAired: DateTime?,
        @field:SerializedName("dateReleased") val dateReleased: DateTime?
) : LinkedContent(id, Type.ANIME, image.original, name)