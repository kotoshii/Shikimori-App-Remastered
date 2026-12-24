package com.gnoemes.shikimori.entity.club.domain

import com.google.gson.annotations.SerializedName

/** Who may comment in a club's topics. */
enum class ClubCommentPolicy {
    @SerializedName("free")
    FREE,
    @SerializedName("members")
    MEMBERS,
    @SerializedName("admins")
    ADMINS
}
