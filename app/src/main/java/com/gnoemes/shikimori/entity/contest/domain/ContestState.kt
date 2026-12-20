package com.gnoemes.shikimori.entity.contest.domain

import com.google.gson.annotations.SerializedName

//tools/check_enums.py compares the values with the live ones
enum class ContestState {
    /** A draft. */
    @SerializedName("created")
    CREATED,
    /** The users suggest who takes part. */
    @SerializedName("proposing")
    PROPOSING,
    @SerializedName("started")
    STARTED,
    @SerializedName("finished")
    FINISHED
}
