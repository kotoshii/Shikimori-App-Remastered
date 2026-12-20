package com.gnoemes.shikimori.entity.roles.domain

import com.gnoemes.shikimori.entity.common.domain.Image
import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.gnoemes.shikimori.entity.common.domain.Type
import com.google.gson.annotations.SerializedName

//saved on the device as JSON (HomeCopyStore): fixed names (BUGS #21)
data class Character(
        @field:SerializedName("id") val id: Long,
        @field:SerializedName("name") val name: String,
        @field:SerializedName("nameRu") val nameRu: String?,
        @field:SerializedName("image") val image: Image,
        @field:SerializedName("url") val url: String
) : LinkedContent(id, Type.CHARACTER, image.original, name)