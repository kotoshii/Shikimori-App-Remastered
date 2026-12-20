package com.gnoemes.shikimori.entity.common.domain

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

//saved on the device as JSON (HomeCopyStore): fixed names (BUGS #21)
@Parcelize
data class Image(
        @field:SerializedName("original") val original: String?,
        @field:SerializedName("preview") val preview: String?,
        @field:SerializedName("x96") val x96: String?,
        @field:SerializedName("x48") val x48: String?
) : Parcelable