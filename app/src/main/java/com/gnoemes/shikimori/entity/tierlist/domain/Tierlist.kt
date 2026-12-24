package com.gnoemes.shikimori.entity.tierlist.domain

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.topic.domain.TopicMarks
import org.joda.time.DateTime

/** A tierlist with the board of one user. Its entries are only ids: their names are the api's ([TierlistEntry]). */
data class Tierlist(
        /** The page of this board on the site. */
        val url: String,
        /** Where it is discussed. */
        val topicId: Long,
        val name: String,
        val marks: TopicMarks,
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
        val pool: List<Long>,
        /** Where all the users have put its entries: 30 of them at most, in the site's order. */
        val results: List<TierlistResult>,
        val fillersCount: Int,
        /** Some of those who have filled it: 18 at most. */
        val fillers: List<TierlistFiller>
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

/** [counts]: how many users have put the entry in a tier, by the tiers' keys and in their order; a tier with nobody is missing. */
data class TierlistResult(val id: Long, val counts: Map<String, Int>)
