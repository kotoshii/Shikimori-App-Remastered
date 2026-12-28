package com.gnoemes.shikimori.data.repository.topic

import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.topic.domain.Topic
import com.gnoemes.shikimori.entity.topic.domain.TopicEvent
import com.gnoemes.shikimori.entity.topic.domain.TopicType
import com.gnoemes.shikimori.entity.user.domain.UserBrief
import com.gnoemes.shikimori.entity.user.domain.UserImage
import io.reactivex.Single
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** A block of a fixed size stays full when topics were dropped from the pages. */
class FirstTopicsTest {

    private val asked = mutableListOf<Int>()

    @Test
    fun `a full page is enough`() {
        assertEquals(listOf<Long>(1, 2, 3), first(3, listOf(1, 2, 3), listOf(4, 5, 6)))
        assertEquals(listOf(1), asked)
    }

    @Test
    fun `the next ones stand in for those that were dropped`() {
        assertEquals(listOf<Long>(1, 3, 4), first(3, listOf(1, 3), listOf(4, 5, 6)))
        assertEquals(listOf(1, 2), asked)
    }

    @Test
    fun `the spare ones of a page stand in with no second request`() {
        assertEquals(listOf<Long>(2, 3), first(2, listOf(2, 3, 4), listOf(5)))
        assertEquals(listOf(1), asked)
    }

    @Test
    fun `a page with none left is not the end`() {
        assertEquals(listOf<Long>(2), first(1, listOf(), listOf(2)))
    }

    @Test
    fun `a topic that moved to the next page meanwhile counts once`() {
        assertEquals(listOf<Long>(1, 2, 3), first(3, listOf(1, 2), listOf(2, 3)))
    }

    @Test
    fun `a list that ends gives what it has`() {
        assertEquals(listOf<Long>(1), first(3, listOf(1)))
    }

    @Test
    fun `a club's own topic comes apart, and the ignored ones are not counted`() {
        val loaded = listOf(topic(1), topic(2, TopicType.CLUB), topic(3), topic(4), topic(5))
        val club = clubTopics(loaded, ignored = setOf(3), asked = 30, count = 2)
        assertEquals(2L, club.own?.id)
        assertEquals(listOf<Long>(1, 4), club.others.items.map { it.id })
        assertEquals(3, club.others.total)
    }

    @Test
    fun `a full page of a club's topics does not tell how many there are`() {
        val club = clubTopics(List(5) { topic(it + 1L) }, ignored = emptySet(), asked = 5, count = 4)
        assertNull(club.own)
        assertEquals(4, club.others.items.size)
        assertNull(club.others.total)
    }

    private fun first(count: Int, vararg pages: List<Long>): List<Long> = firstTopics(count) { page ->
        asked += page
        Single.just(Page(pages.getOrNull(page - 1).orEmpty().map(::topic), isLast = page > pages.size))
    }.blockingGet().map { it.id }

    private fun topic(id: Long, type: TopicType = TopicType.DEFAULT): Topic {
        val date = DateTime(2026, 12, 24, 0, 0, DateTimeZone.UTC)
        return Topic(
                id, "", null, null, null, date, 0, "", "",
                UserBrief(1, "", null, UserImage(null, null, null, null, null, null, null), date, null, null, null, null, null),
                type, Type.UNKNOWN, null, null, null, false, TopicEvent.NONE, null)
    }
}
