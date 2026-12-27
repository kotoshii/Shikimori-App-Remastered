package com.gnoemes.shikimori.entity.common.data

import com.google.gson.annotations.SerializedName

data class ImageResponse(
        @field:SerializedName("original") val original: String?,
        //a club's logo has a «main» in its place, 215 px at most
        @field:SerializedName("preview", alternate = ["main"]) val preview: String?,
        @field:SerializedName("x96") val x96: String?,
        @field:SerializedName("x48") val x48: String?
)