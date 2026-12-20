package com.gnoemes.shikimori.entity.home.domain

import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.gnoemes.shikimori.entity.rates.domain.UserRate
import com.gnoemes.shikimori.entity.user.domain.UserHistory

/** The newest [entry] of the user's history that is about a title, and the [title]'s entry in their list, if it has one. */
data class LastActivity(
        val entry: UserHistory,
        val title: LinkedContent,
        val rate: UserRate?
)
