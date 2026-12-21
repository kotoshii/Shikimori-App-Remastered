package com.gnoemes.shikimori.entity.tierlist.domain

import com.gnoemes.shikimori.entity.common.domain.Type
import org.joda.time.DateTime

/** A tierlist with the board of one user. Its entries are only ids: their names are the api's ([TierlistEntry]). */
data class Tierlist(
        /** The page of this board on the site. */
        val url: String,
        val name: String,
        val votesFor: Int,
        val votesAgainst: Int,
        val entriesCount: Int,
        /** Null when it was never edited. */
        val editedAt: DateTime?,
        /** What its entries are: anime, manga, ranobe, characters or people. */
        val type: Type,
        /** Whose board it is. */
        val nickname: String,
        val tiers: List<Tier>,
        /** The entries that are in no tier. */
        val pool: List<Long>
) {

    val isFilled: Boolean
        get() = tiers.any { it.entries.isNotEmpty() }

    val entries: List<Long>
        get() = tiers.flatMap { it.entries } + pool
}

data class Tier(
        /** «s», «a»…: gives the tier its colour. */
        val key: String,
        /** The author's own: «Да, это ужас!». */
        val name: String,
        val entries: List<Long>
)
