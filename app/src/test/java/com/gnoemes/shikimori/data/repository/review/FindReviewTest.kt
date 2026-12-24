package com.gnoemes.shikimori.data.repository.review

import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.review.domain.ReviewCard
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import io.reactivex.Single
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** One review is looked for in its author's list. Here the list has 5 reviews a page, and a review's day is its id, from the newest. */
class FindReviewTest {

    private val asked = mutableListOf<Int>()

    @Test
    fun `one on the first page takes one request`() {
        assertEquals(100L, find(100, list(100)))
        assertEquals(listOf(1), asked)
    }

    @Test
    fun `a deep one is found by halves`() {
        //the 25th page of 32
        assertEquals(38L, find(38, list(160)))
        assertEquals(listOf(1, 2, 4, 8, 16, 32, 24, 28, 26, 25), asked)
    }

    @Test
    fun `every review of a list is found`() {
        listOf(1L, 5L, 6L, 43L, 200L).forEach { size ->
            (1..size).forEach { id ->
                asked.clear()
                assertEquals(id, find(id, list(size)))
                assertTrue("$id of $size: $asked", asked.size <= 12 && asked.size == asked.distinct().size)
            }
        }
    }

    @Test
    fun `one that is not in the list is not found`() {
        (1L..43L).forEach { id -> assertNull(find(id, list(43) - id)) }
        assertNull(find(44, list(43)))
        assertNull(find(1, emptyList()))
    }

    @Test
    fun `a comment made a review keeps its old date with a new id`() {
        val converted = card(id = 999, day = 7)
        val cards = list(43).filterNot { it == 7L }.map { card(it, it) }
        assertEquals(999L, findReview(999, converted.dateCreated, load = pages((cards + converted).sortedByDescending { it.dateCreated })).blockingGet()?.id)
    }

    @Test
    fun `a page that fails fails it all`() {
        val pages = pages(list(43).map { card(it, it) })
        findReview(1, date(1)) { page -> if (page < 4) pages(page) else Single.error(IllegalStateException()) }
                .test().assertError(IllegalStateException::class.java)
    }

    private fun list(size: Long): List<Long> = (size downTo 1L).toList()

    private fun find(id: Long, list: List<Long>): Long? = findReview(id, date(id), load = pages(list.map { card(it, it) })).blockingGet()?.id

    //as the site: nothing past the end
    private fun pages(cards: List<ReviewCard>): (Int) -> Single<Page<ReviewCard>> = { page ->
        asked += page
        Single.just(Page(cards.drop((page - 1) * 5).take(5), isLast = page * 5 >= cards.size))
    }

    private fun card(id: Long, day: Long) = ReviewCard(id, ReviewOpinion.NEUTRAL, 0, 0, date(day))

    private fun date(day: Long): DateTime = DateTime(2026, 1, 1, 0, 0, DateTimeZone.UTC).plusDays(day.toInt())
}
