package com.gnoemes.shikimori.presentation.presenter.common.paginator

import com.gnoemes.shikimori.entity.common.domain.Page
import io.reactivex.Single
import org.junit.Assert.assertEquals
import org.junit.Test

/** Against a server that cuts its pages by position and sends one row more, as `/api/comments` does (live, 2026-12-24). */
class GaplessPagesTest {

    private val limit = 5

    //the newest first
    private val server = (20L downTo 1L).toMutableList()
    private val asked = mutableListOf<Int>()

    private val pages = GaplessPages(::request) { it }

    //as the topic page keeps them
    private var shown = emptyList<Long>()

    private fun request(page: Int): Single<Page<Long>> = Single.fromCallable {
        asked += page
        Page.withExtraRow(server.drop((page - 1) * limit).take(limit + 1), limit) { it }
    }

    private fun load(page: Int): Page<Long> = pages.load(page).blockingGet().also { shown = (shown + it.items).distinct() }

    @Test
    fun `without a change each page is asked for once`() {
        (1..4).forEach { load(it) }
        assertEquals((20L downTo 1L).toList(), shown)
        assertEquals(listOf(1, 2, 3, 4), asked)
    }

    @Test
    fun `a row deleted from a page that is here does not hide another one`() {
        load(1)
        server -= 18L
        load(2)
        assertEquals((20L downTo 10L).toList(), shown)
        load(3)
        load(4)
        assertEquals((20L downTo 1L).toList(), shown)
        assertEquals(listOf(1, 2, 1, 3, 4), asked)
    }

    @Test
    fun `several deleted rows, from two pages`() {
        load(1)
        load(2)
        server -= listOf(19L, 17L, 12L)
        load(3)
        assertEquals((20L downTo 3L).toList(), shown)
    }

    @Test
    fun `a new row does not come between the old ones`() {
        load(1)
        server -= listOf(19L, 18L)
        server.add(0, 21L)
        load(2)
        assertEquals((20L downTo 10L).toList(), shown)
    }

    @Test
    fun `new rows alone need no page again`() {
        load(1)
        server.add(0, 21L)
        load(2)
        assertEquals((20L downTo 12L).toList(), shown)
        assertEquals(listOf(1, 2), asked)
    }

    @Test
    fun `the first row of the next page is the deleted one`() {
        load(1)
        server -= 15L
        load(2)
        assertEquals((20L downTo 16L) + (14L downTo 10L), shown)
    }

    @Test
    fun `what is left has moved to the page before, and the next one is empty`() {
        server.retainAll { it > 14L }
        load(1)
        server -= 20L
        val last = load(2)
        assertEquals((20L downTo 15L).toList(), shown)
        assertEquals(true, last.isLast)
    }

    @Test
    fun `after a refresh the old pages do not count`() {
        load(1)
        load(2)
        server -= 20L
        val first = request(1).blockingGet()
        pages.startFrom(first)
        shown = first.items
        asked.clear()
        load(2)
        assertEquals((19L downTo 10L).toList(), shown)
        assertEquals(listOf(2), asked)
    }
}
