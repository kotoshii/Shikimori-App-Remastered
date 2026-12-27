package com.gnoemes.shikimori.entity.contest.domain

import com.google.gson.annotations.SerializedName

//tools/check_enums.py compares the values with the live ones
enum class ContestRoundState {
    @SerializedName("created")
    CREATED,
    @SerializedName("started")
    STARTED,
    @SerializedName("finished")
    FINISHED
}
