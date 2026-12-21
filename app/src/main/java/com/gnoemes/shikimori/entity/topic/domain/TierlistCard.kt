package com.gnoemes.shikimori.entity.topic.domain

/** What the api's topic of a tierlist lacks. */
data class TierlistCard(
        val name: String,
        val votesFor: Int,
        val votesAgainst: Int
)
