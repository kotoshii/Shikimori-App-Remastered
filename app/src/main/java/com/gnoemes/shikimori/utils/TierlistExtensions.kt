package com.gnoemes.shikimori.utils

import androidx.annotation.ColorRes
import com.gnoemes.shikimori.R

/** The colour of a tierlist's tier by its key: the site's own; a tier with any other key is grey there too. */
@ColorRes
fun tierColorRes(key: String): Int = when (key) {
    "s" -> R.color.tier_s
    "a" -> R.color.tier_a
    "b" -> R.color.tier_b
    "c" -> R.color.tier_c
    "d" -> R.color.tier_d
    else -> R.color.tier_other
}
