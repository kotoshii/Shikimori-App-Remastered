package com.gnoemes.shikimori.domain.topic

import com.gnoemes.shikimori.entity.topic.domain.Topic

/**
 * The 12 lines of the site's «Контент» block, but for its contests: the 6 newest of the three kinds mixed, then 2 more of
 * each kind. The site picks one of those 2 at random; here both are the newest left.
 */
internal class ContentLines(critiques: List<Topic>, articles: List<Topic>, collections: List<Topic>) {

    private val mixed = newest(critiques + articles + collections).take(MIXED_COUNT)
    private val critiquesLeft = left(critiques)

    val all: List<Topic> = mixed + critiquesLeft.take(MORE_COUNT) + left(articles).take(MORE_COUNT) + left(collections).take(MORE_COUNT)

    /**
     * Whether the critiques given were too few to know the lines. Only they are read page by page: their list comes newest
     * first, and each is heavy.
     */
    val needsMoreCritiques: Boolean = critiquesLeft.size < MORE_COUNT

    private fun left(topics: List<Topic>): List<Topic> {
        val shown = mixed.map { it.id }
        return newest(topics).filter { it.id !in shown }
    }

    private fun newest(topics: List<Topic>) = topics.sortedByDescending { it.dateCreated }

    private companion object {
        const val MIXED_COUNT = 6
        const val MORE_COUNT = 2
    }
}
