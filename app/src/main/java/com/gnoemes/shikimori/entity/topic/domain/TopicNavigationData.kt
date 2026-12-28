package com.gnoemes.shikimori.entity.topic.domain

import android.os.Parcelable
import com.gnoemes.shikimori.entity.review.domain.ReviewCard
import kotlinx.parcelize.Parcelize

/** Opens a topic. A card in a list also knows what the page shows before, or in place of, what its own request brings. */
@Parcelize
data class TopicNavigationData(
        val id: Long,
        /** The page's title until the topic is here. */
        val forumName: String? = null,
        /** The page's own answer can call an article only «Обсуждение статьи» (API_COVERAGE.md §0). */
        val title: String? = null,
        /** Null when they are not known, and for a topic that has none. */
        val marks: TopicMarks? = null,
        /** Of a review opened from its title's reviews: its opinion and votes, which the page then does not ask the site for. */
        val review: ReviewCard? = null
) : Parcelable {

    constructor(topic: Topic, marks: TopicMarks?) : this(topic.id, topic.forumName, topic.title, marks)
}
