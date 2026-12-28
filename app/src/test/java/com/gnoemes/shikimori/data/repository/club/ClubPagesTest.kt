package com.gnoemes.shikimori.data.repository.club

import io.reactivex.Single
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Collections

/** A page of a club's full list is three pages of the api, which are short. */
class ClubPagesTest {

    private val asked = Collections.synchronizedList(mutableListOf<Int>())

    @Test
    fun `a page that is not full is all there is, with no other request`() {
        val page = load(page = 1, count = 1)
        assertEquals(listOf(0), page.items)
        assertTrue(page.isLast)
        assertEquals(listOf(1), asked)
    }

    @Test
    fun `after a full page come the next two, in their order`() {
        val page = load(page = 1, count = 100)
        assertEquals(List(6) { it }, page.items)
        assertFalse(page.isLast)
        assertEquals(listOf(1, 2, 3), asked.sorted())
    }

    @Test
    fun `the next page of the list goes on from there`() {
        val page = load(page = 2, count = 100)
        assertEquals(List(6) { it + 6 }, page.items)
        assertEquals(listOf(4, 5, 6), asked.sorted())
    }

    @Test
    fun `one full page and no more ends the list`() {
        val page = load(page = 1, count = 2)
        assertEquals(listOf(0, 1), page.items)
        assertTrue(page.isLast)
    }

    @Test
    fun `nothing after three full pages is the end`() {
        val page = load(page = 2, count = 6)
        assertEquals(emptyList<Int>(), page.items)
        assertTrue(page.isLast)
    }

    /** From an api with [count] rows, two a page. */
    private fun load(page: Int, count: Int) = joinPages(page, size = 2) { apiPage ->
        asked += apiPage
        Single.fromCallable { List(count) { it }.drop((apiPage - 1) * 2).take(2) }
    }.blockingGet()
}
