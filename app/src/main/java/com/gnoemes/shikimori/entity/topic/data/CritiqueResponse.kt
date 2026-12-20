package com.gnoemes.shikimori.entity.topic.data

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

/**
 * What a critique's topic has in [TopicResponse.linked]. [target] is the anime or the manga, raw as `linked` is:
 * its url says which. The critique's text comes in the topic too, so it is not read here.
 */
data class CritiqueResponse(
        @field:SerializedName("target") val target: JsonElement?,
        //null: the author gave no such score (3 of 6 critiques had none, 2026-12-18)
        @field:SerializedName("storyline") val storyline: Int?,
        @field:SerializedName("characters") val characters: Int?,
        @field:SerializedName("animation") val animation: Int?,
        @field:SerializedName("music") val music: Int?,
        @field:SerializedName("overall") val overall: Int?,
        @field:SerializedName("votes_for") val votesFor: Int,
        //those against are the rest
        @field:SerializedName("votes_count") val votesCount: Int
)
