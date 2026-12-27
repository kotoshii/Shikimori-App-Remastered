package com.gnoemes.shikimori.entity.club.presentation

/** The third line of a club's row, which comes later than the rest of it. */
sealed class ClubNumbersState {

    object Loading : ClubNumbersState()

    data class Loaded(
            val members: String,
            val comments: String?,
            val owner: String,
            val ownerAvatar: String
    ) : ClubNumbersState()
}
