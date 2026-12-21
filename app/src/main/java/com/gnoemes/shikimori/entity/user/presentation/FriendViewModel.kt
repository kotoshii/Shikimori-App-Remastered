package com.gnoemes.shikimori.entity.user.presentation

/** A user in a list of users: a friend, or one who has filled a tierlist. */
data class FriendViewModel(
        val id: Long,
        val avatarUrl: String?,
        val name: String,
        /** Null where it is not known. */
        val lastOnline: String?
)