package com.gnoemes.shikimori.entity.topic.domain

import com.gnoemes.shikimori.entity.common.domain.LinkedContent
import com.google.gson.annotations.SerializedName

//saved on the device as JSON (HomeCopyStore): fixed names (BUGS #21)
/** A critique: the title it is about, the scores its author gave, in the site's order, and the readers' votes. */
data class Critique(
        @field:SerializedName("target") val target: LinkedContent,
        @field:SerializedName("scores") val scores: List<CritiqueScore>,
        @field:SerializedName("votesFor") val votesFor: Int,
        @field:SerializedName("votesAgainst") val votesAgainst: Int
)

/** [value] is out of 10. */
data class CritiqueScore(@field:SerializedName("kind") val kind: Kind, @field:SerializedName("value") val value: Int) {
    enum class Kind { STORYLINE, CHARACTERS, ANIMATION, MUSIC, OVERALL }
}
