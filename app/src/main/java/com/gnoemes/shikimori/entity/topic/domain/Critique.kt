package com.gnoemes.shikimori.entity.topic.domain

import com.gnoemes.shikimori.entity.common.domain.LinkedContent

/** A critique: the title it is about, the scores its author gave, in the site's order, and the readers' votes. */
data class Critique(
        val target: LinkedContent,
        val scores: List<CritiqueScore>,
        val votesFor: Int,
        val votesAgainst: Int
)

/** [value] is out of 10. */
data class CritiqueScore(val kind: Kind, val value: Int) {
    enum class Kind { STORYLINE, CHARACTERS, ANIMATION, MUSIC, OVERALL }
}
