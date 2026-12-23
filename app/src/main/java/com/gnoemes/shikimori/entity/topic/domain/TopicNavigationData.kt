package com.gnoemes.shikimori.entity.topic.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/** Opens a topic. A card in a list also knows what the page shows before, or in place of, what its own request brings. */
@Parcelize
data class TopicNavigationData(
        val id: Long,
        /** The page's title until the topic is here. */
        val forumName: String? = null,
        /** The page's own answer can call an article only «Обсуждение статьи» (API_COVERAGE.md §0). */
        val title: String? = null
) : Parcelable {

    constructor(topic: Topic) : this(topic.id, topic.forumName, topic.title)
}
