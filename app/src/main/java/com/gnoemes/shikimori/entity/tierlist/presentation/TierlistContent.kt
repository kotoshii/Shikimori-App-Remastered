package com.gnoemes.shikimori.entity.tierlist.presentation

import com.gnoemes.shikimori.entity.common.presentation.richtext.RichText
import com.gnoemes.shikimori.entity.rates.domain.RateStatus
import com.gnoemes.shikimori.entity.tierlist.domain.Tierlist
import com.gnoemes.shikimori.entity.tierlist.domain.TierlistEntry
import com.gnoemes.shikimori.entity.topic.presentation.TopicUserViewModel

/** All that a tierlist's page shows, as it was loaded: the site's page, the api's names and the tierlist's topic. */
data class TierlistContent(
        /** For the head, which is the same with every board. */
        val tierlist: Tierlist,
        /** Null until the board on screen loads, or when it did not ([hasBoardFailed]). */
        val board: Tierlist?,
        val hasBoardFailed: Boolean,
        val owner: BoardOwner,
        /** The user can choose between their own board and the author's. */
        val hasSwitch: Boolean,
        /** Null when they did not load. */
        val entries: Map<Long, TierlistEntry>?,
        /** Null when it did not load. */
        val topic: TierlistTopicViewModel?,
        val isGuest: Boolean,
        val statuses: Map<Long, RateStatus>,
        val isPoolOpen: Boolean
)

/** Whose board a tierlist's page shows. */
enum class BoardOwner {
    ME,
    AUTHOR,
    OTHER
}

data class TierlistTopicViewModel(
        val author: TopicUserViewModel,
        val description: RichText,
        val commentsCount: Long
)
