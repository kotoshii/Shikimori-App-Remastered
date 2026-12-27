package com.gnoemes.shikimori.entity.common.domain

/** A title, a character or a person that a page of the app knows only by its id, with what the api calls it. */
data class NamedEntry(
        val id: Long,
        val name: String,
        val nameRu: String?,
        /** Null when shikimori has no poster, or hides it as 18+. */
        val posterUrl: String?
)
