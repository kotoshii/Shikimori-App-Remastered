package com.gnoemes.shikimori.entity.common.data

import com.google.gson.annotations.SerializedName

/** A page of a list of the site: its rows as ready HTML; null past the last page. */
data class SitePageResponse(
        @field:SerializedName("content") val content: String?,
        /** What loads the next page; empty on the last one. */
        @field:SerializedName("postloader") val postloader: String?
)
