package com.gnoemes.shikimori.entity.common.domain

import com.google.gson.annotations.SerializedName

//saved on the device as JSON (HomeCopyStore): fixed names (BUGS #21)
abstract class LinkedContent(
        @field:SerializedName("linkedId") val linkedId: Long,
        @field:SerializedName("linkedType") val linkedType: Type,
        @field:SerializedName("imageUrl") val imageUrl: String?,
        @field:SerializedName("linkedName") val linkedName: String
)