package com.gnoemes.shikimori.entity.tierlist.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/** Opens a tierlist with the board of [userId], or, when it is null, with the user's own; a guest gets the author's. */
@Parcelize
data class TierlistNavigationData(
        val id: Long,
        val topicId: Long,
        val authorId: Long,
        /** Known to be 18+. */
        val isCensored: Boolean,
        val userId: Long? = null
) : Parcelable
