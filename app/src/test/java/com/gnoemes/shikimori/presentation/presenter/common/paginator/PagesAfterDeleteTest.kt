package com.gnoemes.shikimori.presentation.presenter.common.paginator

import com.gnoemes.shikimori.entity.common.domain.Page
import io.reactivex.Single
import org.junit.Assert.assertEquals
import org.junit.Test

/** Against a server that cuts its pages by position and gives the last page again past the end, as the site does (live, 2026-12-28). */
class PagesAfterDeleteTest {

    private val limit = 5

    //the newest first
    private val server = (17L downTo 1L).toMutableList()
    private val asked = mutableListOf<Int>()

    //what the server does between two requests of one load
    private var afterRequest: () -> Unit = {}

    private val pages = PagesAfterDelete(::request)

    //as the screen keeps them: the deleted ones too
    private var loaded = emptyList<Long>()
    private val gone = mutableSetOf<Long>()
    private val running = mutableSetOf<Long>()

    private val shown: List<Long>
        get() = loaded.distinct() - gone

    private fun request(page: Int): Single<Page<Long>> = Single.fromCallable {
        asked += page
        val last = (server.size + limit - 1) / limit
        val rows = server.chunked(limit)[minOf(page, last) - 1]
        Page(rows, isLast = page >= last).also { afterRequest() }
    }

    private fun load(page: Int): Page<Long> = pages.load(page, gone.intersect(loaded), running.intersect(loaded)).blockingGet()
            .also { loaded = if (page == 1) it.items else loaded + it.items }

    private fun delete(id: Long) {
        server -= id
        running -= id
        gone += id
    }

    @Test
    fun `without a delete each page is asked for once`() {
        (1..4).forEach { load(it) }
        assertEquals((17L downTo 1L).toList(), shown)
        assertEquals(listOf(1, 2, 3, 4), asked)
    }

    @Test
    fun `after a delete the page before is asked for again, once`() {
        load(1)
        load(2)
        delete(16)
        load(3)
        assertEquals((17L downTo 2L).toList() - 16L, shown)
        load(4)
        assertEquals((17L downTo 1L).toList() - 16L, shown)
        assertEquals(listOf(1, 2, 3, 2, 4), asked)
    }

    @Test
    fun `a page that comes while the server deletes`() {
        load(1)
        running += 16L
        //the server has deleted it, and its answer is not here yet
        server -= 16L
        load(2)
        assertEquals((17L downTo 7L).toList(), shown)
        delete(16)
        load(3)
        load(4)
        assertEquals((17L downTo 1L).toList() - 16L, shown)
    }

    @Test
    fun `a delete between the two requests of a load`() {
        load(1)
        running += 16L
        afterRequest = { server -= 16L }
        load(2)
        afterRequest = {}
        assertEquals((17L downTo 8L).toList(), shown)
        delete(16)
        load(3)
        load(4)
        assertEquals((17L downTo 1L).toList() - 16L, shown)
    }

    @Test
    fun `the delete takes the last page away`() {
        server -= 17L
        (1..3).forEach { load(it) }
        delete(16)
        val page = load(4)
        assertEquals((15L downTo 1L).toList(), shown)
        assertEquals(true, page.isLast)
    }

    @Test
    fun `a delete that the server refused leaves the pages as they were`() {
        load(1)
        running += 16L
        running -= 16L
        load(2)
        assertEquals(listOf(1, 2), asked)
    }

    @Test
    fun `a page that failed is made up for with the next try`() {
        load(1)
        delete(16)
        afterRequest = { error("no network") }
        pages.load(2, gone, running).test().assertFailure(IllegalStateException::class.java)
        afterRequest = {}
        load(2)
        assertEquals((17L downTo 7L).toList() - 16L, shown)
    }

    @Test
    fun `a refresh starts anew`() {
        load(1)
        delete(16)
        load(1)
        asked.clear()
        load(2)
        assertEquals(listOf(2), asked)
        assertEquals((17L downTo 7L).toList() - 16L, shown)
    }

    //the server had cut the page before it deleted the row
    @Test
    fun `a refresh that still brings the deleted row`() {
        load(1)
        server -= 16L
        gone += 16L
        loaded = (17L downTo 13L).toList()
        load(2)
        assertEquals((17L downTo 7L).toList() - 16L, shown)
    }
}
