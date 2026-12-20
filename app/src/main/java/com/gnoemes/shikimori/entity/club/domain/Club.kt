package com.gnoemes.shikimori.entity.club.domain

import com.gnoemes.shikimori.entity.common.domain.Image
import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.gnoemes.shikimori.entity.common.domain.Type
import com.google.gson.annotations.SerializedName

//saved on the device as JSON (HomeCopyStore): fixed names (BUGS #21)
data class Club(
        @field:SerializedName("id") val id: Long,
        @field:SerializedName("name") val name: String,
        @field:SerializedName("image") val image: Image,
        @field:SerializedName("isCensored") val isCensored: Boolean,
        @field:SerializedName("policyJoin") val policyJoin: ClubPolicy,
        @field:SerializedName("policyComment") val policyComment: ClubCommentPolicy
) : LinkedContent(id, Type.CLUB, image.original, name)