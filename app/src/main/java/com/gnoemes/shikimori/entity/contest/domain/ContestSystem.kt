package com.gnoemes.shikimori.entity.contest.domain

import com.google.gson.annotations.SerializedName

/** How the members meet. */
//tools/check_enums.py compares the values with the live ones
enum class ContestSystem {
    /** Every member plays every round, against one with about as many points. */
    @SerializedName("swiss")
    SWISS,
    /** A member is out after the second defeat. */
    @SerializedName("double_elimination")
    DOUBLE_ELIMINATION,
    /** A member is out after the first defeat. */
    @SerializedName("play_off")
    PLAY_OFF
}
