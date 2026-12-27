package com.gnoemes.shikimori.entity.contest.presentation

import com.gnoemes.shikimori.entity.common.domain.NamedEntry
import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText
import com.gnoemes.shikimori.entity.contest.domain.ContestDetails

/** All that a contest's page shows, as it was loaded, and what the user has chosen on it. */
data class ContestContent(
        val contest: ContestDetails,
        val description: RichText,
        /** By their ids; one that was deleted from the site is missing. */
        val members: Map<Long, NamedEntry>,
        /** Null when the contest has no topic. */
        val discussion: ContestDiscussion?,
        /** Null while there are no rounds. */
        val tab: ContestTab?,
        /** What of a finished round shows. */
        val part: ContestRoundPart
)

/** «Обсуждение» on a contest's page. */
sealed class ContestDiscussion {

    data class Loaded(val commentsCount: Long) : ContestDiscussion()

    /** After a tap on [Failed]. */
    data object Loading : ContestDiscussion()

    data object Failed : ContestDiscussion()
}

/** What a contest's page shows under its description. */
sealed class ContestTab {

    /** «Итоги» of a finished contest, «Рейтинг» of one that goes on. */
    data object Standings : ContestTab()

    /** The round with this `ContestRound.key`. */
    data class Round(val key: String) : ContestTab()
}

enum class ContestRoundPart {
    MATCHES,
    /** The standings when the round was over. */
    RATING
}
