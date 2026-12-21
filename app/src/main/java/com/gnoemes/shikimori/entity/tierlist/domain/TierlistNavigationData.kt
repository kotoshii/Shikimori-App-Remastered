package com.gnoemes.shikimori.entity.tierlist.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/** Opens a tierlist with the board of [userId], or, when it is null, with the user's own; a guest gets the author's. */
@Parcelize
data class TierlistNavigationData(
        val id: Long,
        /** Null when only the tierlist is known, as from a link. */
        val authorId: Long? = null,
        /** Known to be 18+. */
        val isCensored: Boolean = false,
        val userId: Long? = null
) : Parcelable
