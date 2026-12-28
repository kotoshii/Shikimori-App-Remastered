package com.gnoemes.shikimori.entity.common.presentation

/** A user in a sideways row: the picture and the nickname under it. [isOnline]: with the dot of a user who is on the site now. */
data class AvatarTileViewModel(val id: Long, val name: String, val avatarUrl: String?, val isOnline: Boolean = false)
