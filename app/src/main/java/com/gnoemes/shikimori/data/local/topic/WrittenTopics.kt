package com.gnoemes.shikimori.data.local.topic

import com.gnoemes.shikimori.entity.forum.domain.ForumType
import javax.inject.Inject
import javax.inject.Singleton

/**
 * How many topics the user has started in each section since the app was opened. A list that waits under the form compares it as
 * it comes back on screen, and loads anew for a topic that it does not have yet (P15-T6 Q5 a).
 */
@Singleton
class WrittenTopics @Inject constructor() {

    private val counts = HashMap<ForumType, Int>()

    @Synchronized
    fun add(section: ForumType) {
        counts[section] = (counts[section] ?: 0) + 1
    }

    /** In the list of [forum], which can be the list of all of them. */
    @Synchronized
    fun count(forum: ForumType): Int = if (forum == ForumType.ALL) counts.values.sum() else counts[forum] ?: 0
}
