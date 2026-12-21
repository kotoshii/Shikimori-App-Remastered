package com.gnoemes.shikimori.domain.topic

import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicEvent
import com.gnoemes.shikimori.entity.topic.domain.TopicType
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.gnoemes.shikimori.entity.user.domain.UserImage
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The topics of the site's block on 2026-10-06 (DOCS knowledge/CONTENT_BLOCK.md): id and the day it was written. */
class ContentLinesTest {

    private val now = DateTime(2026, 10, 6, 12, 0, DateTimeZone.UTC)

    private val critiques = listOf(
            topic(646746, 10, 4), topic(642699, 8, 29), topic(635101, 7, 1), topic(634144, 6, 22))
    private val articles = listOf(
            topic(638066, 7, 15), topic(647029, 10, 6), topic(637325, 7, 10), topic(646412, 10, 1))
    private val collections = listOf(
            topic(643945, 9, 9), topic(646232, 9, 30), topic(645740, 9, 25), topic(646167, 9, 29), topic(645625, 9, 24))

    private fun topic(id: Long, month: Int, day: Int) = Topic(
            id, "", null, null, null, DateTime(2026, month, day, 0, 0, DateTimeZone.UTC), 0, "", "",
            UserBrief(1, "", null, UserImage(null, null, null, null, null, null, null), now, null, null, null, null, null),
            TopicType.DEFAULT, Type.UNKNOWN, null, null, null, false, TopicEvent.NONE, null)

    private fun ids(lines: ContentLines) = lines.all.map { it.id }

    @Test
    fun `the six newest are mixed and two more of each kind follow`() {
        val lines = ContentLines(critiques, articles, collections)

        assertEquals(listOf<Long>(647029, 646746, 646412, 646232, 646167, 645740), ids(lines).take(6))
        assertEquals(listOf<Long>(642699, 635101, 638066, 637325, 645625, 643945), ids(lines).drop(6))
        assertFalse(lines.needsMoreCritiques)
    }

    @Test
    fun `more critiques are needed while fewer than two are left after the mixed ones`() {
        //the first page of three critiques, all of them newer than everything else
        val page = listOf(topic(3, 12, 3), topic(2, 12, 2), topic(1, 12, 1))

        assertTrue(ContentLines(page, articles, collections).needsMoreCritiques)
        assertTrue(ContentLines(page + topic(642699, 8, 29), articles, collections).needsMoreCritiques)
        assertFalse(ContentLines(page + critiques, articles, collections).needsMoreCritiques)
    }

    @Test
    fun `a kind with nothing leaves its lines out`() {
        val lines = ContentLines(emptyList(), articles, collections)

        assertEquals(listOf<Long>(647029, 646412, 646232, 646167, 645740, 645625), ids(lines).take(6))
        assertEquals(listOf<Long>(638066, 637325, 643945), ids(lines).drop(6))
        assertTrue(ContentLines(emptyList(), emptyList(), emptyList()).all.isEmpty())
    }
}
