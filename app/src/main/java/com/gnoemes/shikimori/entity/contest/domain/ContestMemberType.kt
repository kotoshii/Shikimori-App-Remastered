package com.gnoemes.shikimori.entity.contest.domain

import com.gnoemes.shikimori.entity.common.domain.Type
import com.google.gson.annotations.SerializedName

//tools/check_enums.py compares the values with the live ones
enum class ContestMemberType(val type: Type) {
    @SerializedName("anime")
    ANIME(Type.ANIME),
    @SerializedName("character")
    CHARACTER(Type.CHARACTER)
}
