package com.gnoemes.shikimori.entity.home.domain

import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.gnoemes.shikimori.entity.rates.domain.UserRate
import com.gnoemes.shikimori.entity.user.domain.UserHistory
import com.google.gson.annotations.SerializedName

//saved on the device as JSON (HomeCopyStore): fixed names (BUGS #21)
/** The newest [entry] of the user's history that is about a title, and the [title]'s entry in their list, if it has one. */
data class LastActivity(
        @field:SerializedName("entry") val entry: UserHistory,
        @field:SerializedName("title") val title: LinkedContent,
        @field:SerializedName("rate") val rate: UserRate?
)
