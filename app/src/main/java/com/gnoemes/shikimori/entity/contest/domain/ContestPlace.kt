package com.gnoemes.shikimori.entity.contest.domain

/** A member's place in the standings of a contest. */
data class ContestPlace(
        val place: Int,
        val memberId: Long,
        /** A win is 1, a draw is a half. */
        val points: Double,
        /** In all the matches so far. */
        val votes: Int,
        /** How many places up since the round before, below zero when down; 0 after the first round too. */
        val move: Int
)
