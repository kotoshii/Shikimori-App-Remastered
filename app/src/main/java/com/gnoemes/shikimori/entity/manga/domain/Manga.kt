package com.gnoemes.shikimori.entity.manga.domain

import com.gnoemes.shikimori.entity.common.domain.Image
import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.gnoemes.shikimori.entity.common.domain.Status
import com.gnoemes.shikimori.entity.common.domain.Type
import com.google.gson.annotations.SerializedName
import org.joda.time.DateTime

//saved on the device as JSON (HomeCopyStore): fixed names (BUGS #21)
data class Manga(
        @field:SerializedName("id") val id: Long,
        @field:SerializedName("name") val name: String,
        @field:SerializedName("nameRu") val nameRu: String?,
        @field:SerializedName("image") val image: Image,
        @field:SerializedName("url") val url: String,
        @field:SerializedName("type") val type: MangaType,
        @field:SerializedName("score") val score: Double?,
        @field:SerializedName("status") val status: Status,
        @field:SerializedName("volumes") val volumes: Int,
        @field:SerializedName("chapters") val chapters: Int,
        @field:SerializedName("dateAired") val dateAired: DateTime?,
        @field:SerializedName("dateReleased") val dateReleased: DateTime?,
        @field:SerializedName("isRanobe") val isRanobe: Boolean = type.isRanobe
        //a novel is a ranobe wherever it is listed - saying MANGA here opened ranobe in manga mode
        //from search, chronology, similar and related alike, which then searched manga on a genre tap
) : LinkedContent(id, if (isRanobe) Type.RANOBE else Type.MANGA, image.original, name)