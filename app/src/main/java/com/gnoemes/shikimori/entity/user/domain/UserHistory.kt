package com.gnoemes.shikimori.entity.user.domain

import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.google.gson.annotations.SerializedName
import org.joda.time.DateTime

//saved on the device as JSON (HomeCopyStore): fixed names (BUGS #21)
data class UserHistory(
        @field:SerializedName("id") val id: Long,
        @field:SerializedName("dateCreated") val dateCreated: DateTime,
        @field:SerializedName("description") val description: String,
        @field:SerializedName("target") val target: LinkedContent?
)
