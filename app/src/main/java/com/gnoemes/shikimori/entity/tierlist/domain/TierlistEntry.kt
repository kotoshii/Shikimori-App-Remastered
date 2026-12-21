package com.gnoemes.shikimori.entity.tierlist.domain

/** A title, a character or a person in a tierlist. */
data class TierlistEntry(
        val id: Long,
        val name: String,
        val nameRu: String?,
        /** Null when shikimori has no poster, or hides it as 18+. */
        val posterUrl: String?
)
