package com.gnoemes.shikimori.entity.club.domain

/** What only the site's own list of clubs says of a club. */
data class ClubNumbers(
        val members: Int,
        /** Null when the site leaves the number out, as it did for clubs with 1 000 and more (November 2026). */
        val comments: Int?,
        val owner: String,
        val ownerAvatar: String
)

/** A page of the site's list of clubs, by the clubs' ids. */
data class ClubNumbersPage(
        /** Those the site puts above its list, and leaves out of it. */
        val featured: Map<Long, ClubNumbers>,
        val listed: Map<Long, ClubNumbers>,
        val isLast: Boolean
)
