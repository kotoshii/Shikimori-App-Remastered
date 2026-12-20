package com.gnoemes.shikimori.entity.search.presentation

import android.os.Parcelable
import com.gnoemes.shikimori.entity.common.domain.FilterItem
import com.gnoemes.shikimori.entity.common.domain.GenreV2
import kotlinx.parcelize.Parcelize

/** What the catalog opens with: a genre, a studio, or [filter], any other of the filter sheet's choices. */
@Parcelize
data class SearchPayload(
        val genre: GenreV2? = null,
        val studioId: Long?= null,
        val studioName: String? = null,
        val filter: FilterItem? = null
) : Parcelable