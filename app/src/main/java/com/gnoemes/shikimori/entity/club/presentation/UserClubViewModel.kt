package com.gnoemes.shikimori.entity.club.presentation

data class UserClubViewModel(
        val id: Long,
        val logoUrl: String?,
        val name: String,
        val description: String,
        /** An 18+ club, while the app's 18+ setting is off (`ClubLogoView`). */
        val isLogoHidden: Boolean,
        /** Null for no third line. */
        val numbers: ClubNumbersState? = null
)
