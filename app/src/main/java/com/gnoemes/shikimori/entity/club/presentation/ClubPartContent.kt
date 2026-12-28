package com.gnoemes.shikimori.entity.club.presentation

import com.gnoemes.shikimori.entity.topic.domain.TopicNavigationData

/** What stands under the title of a part of a club's page. */
class ClubPartContent(
        /** Empty: the club has none, and the part is not shown. */
        val rows: List<Any>,
        /** How many the club has; null when it is not known. */
        val total: Int?,
        /** What the topics of the part's cards open with, by their ids. */
        val topics: Map<Long, TopicNavigationData> = emptyMap()
)
