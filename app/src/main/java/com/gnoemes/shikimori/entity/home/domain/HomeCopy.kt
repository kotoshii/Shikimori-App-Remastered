package com.gnoemes.shikimori.entity.home.domain

import com.google.gson.annotations.SerializedName
import org.joda.time.DateTime

//all three are saved on the device as JSON (HomeCopyStore): fixed names (BUGS #21)

/** «Главная» as it was loaded last, to show it at once the next time. */
data class HomeCopy(
        @field:SerializedName("viewer") val viewer: HomeViewer,
        @field:SerializedName("blocks") val blocks: Map<HomeBlock, LoadedBlock>
)

/** What the page depends on: the api leaves out the titles and the topics that the 18+ settings hide, the account's too. And where the site is. */
data class HomeViewer(
        /** Null for a guest. */
        @field:SerializedName("user_id") val userId: Long?,
        @field:SerializedName("allows_r18") val allowsR18: Boolean,
        /** The site's domain: the links of the page are on it. */
        @field:SerializedName("site") val site: String
) {
    val isGuest: Boolean
        get() = userId == null
}

data class LoadedBlock(
        @field:SerializedName("content") val content: HomeContent,
        /** When its load began: the same for all the blocks of one load. */
        @field:SerializedName("loaded_at") val loadedAt: DateTime
)
