package com.gnoemes.shikimori.data.local.topic

import com.gnoemes.shikimori.entity.forum.domain.ForumType
import javax.inject.Inject
import javax.inject.Singleton

/**
 * How many topics the user has started in each section since the app was opened, and how often each topic was changed, or got a club's
 * «Рассылка» for a comment. What waits under the form compares it as it comes back on screen: a list loads anew for a topic that it does
 * not have yet (P15-T6 Q5 a), and the page of a topic, or of the club that it is about, for its change.
 */
@Singleton
class WrittenTopics @Inject constructor() {

    private val counts = HashMap<ForumType, Int>()
    private val changes = HashMap<Long, Int>()

    @Synchronized
    fun add(section: ForumType) {
        counts[section] = (counts[section] ?: 0) + 1
    }

    /** In the list of [forum], which can be the list of all of them. */
    @Synchronized
    fun count(forum: ForumType): Int = if (forum == ForumType.ALL) counts.values.sum() else counts[forum] ?: 0

    @Synchronized
    fun addChange(topicId: Long) {
        changes[topicId] = changes(topicId) + 1
    }

    @Synchronized
    fun changes(topicId: Long): Int = changes[topicId] ?: 0
}
