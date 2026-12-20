package com.gnoemes.shikimori.entity.forum.presentation

import androidx.annotation.DrawableRes
import com.gnoemes.shikimori.entity.forum.domain.ForumType

/** A section in the forum list: its icon and, by its type, its name. */
data class ForumRow(val type: ForumType, @DrawableRes val icon: Int)
