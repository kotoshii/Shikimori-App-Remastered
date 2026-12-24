package com.gnoemes.shikimori.entity.rates.domain

import android.os.Parcelable
import com.gnoemes.shikimori.entity.common.domain.Type
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize
import org.joda.time.DateTime

//saved on the device as JSON (HomeCopyStore): fixed names (BUGS #21)
@Parcelize
data class UserRate(
        @field:SerializedName("id") val id: Long? = null,
        @field:SerializedName("userId") val userId: Long? = null,
        @field:SerializedName("targetId") val targetId: Long? = null,
        @field:SerializedName("targetType") val targetType: Type? = null,
        @field:SerializedName("score") val score: Double? = null,
        @field:SerializedName("status") val status: RateStatus? = null,
        @field:SerializedName("rewatches") val rewatches: Int? = null,
        @field:SerializedName("episodes") var episodes: Int? = null,
        @field:SerializedName("volumes") val volumes: Int? = null,
        @field:SerializedName("chapters") var chapters: Int? = null,
        @field:SerializedName("text") val text: String? = null,
        @field:SerializedName("textHtml") val textHtml: String? = null,
        @field:SerializedName("dateCreated") val dateCreated: DateTime? = null,
        @field:SerializedName("dateUpdated") val dateUpdated: DateTime? = null
) : Parcelable
