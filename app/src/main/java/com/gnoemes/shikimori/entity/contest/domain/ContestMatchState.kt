package com.gnoemes.shikimori.entity.contest.domain

import com.google.gson.annotations.SerializedName

//tools/check_enums.py compares the values with the live ones
enum class ContestMatchState {
    @SerializedName("created")
    CREATED,
    @SerializedName("started")
    STARTED,
    /** The votes are being counted: it lasts seconds. */
    @SerializedName("freezed")
    COUNTING,
    @SerializedName("finished")
    FINISHED
}
