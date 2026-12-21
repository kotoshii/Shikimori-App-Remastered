package com.gnoemes.shikimori.entity.tierlist.domain

import com.gnoemes.shikimori.entity.common.domain.Page

/** A user who has filled a tierlist. */
data class TierlistFiller(
        val id: Long,
        val nickname: String,
        val avatarUrl: String
)

/** A page of the users who have filled a tierlist. [count]: how many of them there are on all pages. */
class TierlistFillers(val count: Int, val page: Page<TierlistFiller>)
