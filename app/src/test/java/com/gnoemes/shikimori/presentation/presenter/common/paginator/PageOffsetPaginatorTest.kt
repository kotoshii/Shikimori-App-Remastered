package com.gnoemes.shikimori.presentation.presenter.common.paginator

import com.gnoemes.shikimori.entity.common.domain.Page
import io.reactivex.Single
import io.reactivex.subjects.SingleSubject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** [PageOffsetPaginator.restart]: a first page that the screen has loaded by itself. */
class PageOffsetPaginatorTest {

    private class Screen : ViewController<Int> {
        var data: List<Int> = emptyList()
        var isEmpty = false
        var isAllLoaded = false

        override fun showData(show: Boolean, data: List<Int>) {
            this.data = data.toList()
            isAllLoaded = false
        }

        override fun showEmptyView(show: Boolean) {
            isEmpty = show
        }

        override fun onAllData() {
            isAllLoaded = true
        }

        override fun showEmptyError(show: Boolean, throwable: Throwable?) = Unit
        override fun showRefreshProgress(show: Boolean) = Unit
        override fun showPageProgress(show: Boolean) = Unit
        override fun showError(throwable: Throwable) = Unit
        override fun showPageError(show: Boolean, throwable: Throwable?) = Unit
    }

    private val screen = Screen()
    private val asked = mutableListOf<Int>()
    private var answer: (Int) -> Single<Page<Int>> = { page -> Single.just(Page(listOf(page * 10, page * 10 + 1), isLast = false)) }
    private val paginator = PageOffsetPaginator({ page ->
        asked += page
        answer(page)
    }, screen)

    @Test
    fun `the new first page takes the place of every page loaded, and the second comes after it`() {
        paginator.refresh()
        paginator.loadNewPage()
        assertEquals(listOf(10, 11, 20, 21), screen.data)

        paginator.restart(Page(listOf(5, 6), isLast = false))
        assertEquals(listOf(5, 6), screen.data)

        paginator.loadNewPage()
        assertEquals(listOf(5, 6, 20, 21), screen.data)
        assertEquals(listOf(1, 2, 2), asked)
    }

    @Test
    fun `a page that is still loading does not come after the new first one`() {
        paginator.refresh()
        val late = SingleSubject.create<Page<Int>>()
        answer = { late }
        paginator.loadNewPage()

        paginator.restart(Page(listOf(5, 6), isLast = false))
        assertFalse(late.hasObservers())
        assertEquals(listOf(5, 6), screen.data)
    }

    @Test
    fun `a new first page that is the last ends the list`() {
        paginator.refresh()
        paginator.restart(Page(listOf(5), isLast = true))
        assertTrue(screen.isAllLoaded)

        paginator.loadNewPage()
        assertEquals(listOf(1), asked)
    }

    @Test
    fun `an empty first page empties the list, and the next one fills it`() {
        paginator.refresh()
        paginator.restart(Page(emptyList(), isLast = true))
        assertEquals(emptyList<Int>(), screen.data)
        assertTrue(screen.isEmpty)

        paginator.restart(Page(listOf(5), isLast = true))
        assertEquals(listOf(5), screen.data)
    }

    @Test
    fun `it starts from a first page that had failed`() {
        answer = { Single.error(IllegalStateException()) }
        paginator.refresh()
        paginator.restart(Page(listOf(5, 6), isLast = false))
        assertEquals(listOf(5, 6), screen.data)
    }
}
