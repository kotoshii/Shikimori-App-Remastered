package com.gnoemes.shikimori.entity.common.domain

import com.gnoemes.shikimori.entity.anime.domain.AnimeType

/** A title, a character or a person that a page of the app knows only by its id, with what the api calls it. */
data class NamedEntry(
        val id: Long,
        val name: String,
        val nameRu: String?,
        /** Null when shikimori has no poster, or hides it as 18+. */
        val posterUrl: String?,
        /** This and the rest: only of an anime, and only when they were asked for. */
        val kind: AnimeType? = null,
        val year: Int? = null,
        /** The first one. */
        val studio: String? = null
)
