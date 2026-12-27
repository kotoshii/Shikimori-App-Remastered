package com.gnoemes.shikimori.presentation.presenter.clubs

import com.gnoemes.shikimori.entity.club.domain.ClubNumbers
import com.gnoemes.shikimori.entity.club.domain.ClubNumbersPage
import io.reactivex.Single
import io.reactivex.subjects.SingleSubject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The api's clubs are 1, 2, 3… in its order, 30 a page. The site has [FEATURED] above its list and the others in it, 24 a page.
 * A club has as many members as its id.
 */
class ClubNumbersReaderTest {

    private companion object {
        val FEATURED = listOf(8L, 13L, 17L, 40L, 55L, 90L)
        const val PAGE = 24
    }

    private val asked = mutableListOf<Int>()
    private val answers = HashMap<Int, SingleSubject<ClubNumbersPage>>()
    private val retryErrors = mutableListOf<Throwable>()

    private val reader = ClubNumbersReader(::ask, onChanged = {}, onRetryFailed = { retryErrors += it })

    private fun ask(page: Int): Single<ClubNumbersPage> {
        asked += page
        return SingleSubject.create<ClubNumbersPage>().also { answers[page] = it }
    }

    private fun page(number: Int, clubs: Int = 200, hidden: Set<Long> = emptySet(), featured: List<Long> = FEATURED): ClubNumbersPage {
        val listed = (1L..clubs).filter { it !in featured && it !in hidden }
        return ClubNumbersPage(
                if (number == 1) numbers(featured) else emptyMap(),
                numbers(listed.drop(PAGE * (number - 1)).take(PAGE)),
                isLast = listed.size <= PAGE * number
        )
    }

    private fun numbers(clubs: List<Long>) = clubs.associateWith { ClubNumbers(it.toInt(), 0, "owner", "") }

    private fun answer(number: Int, page: ClubNumbersPage = page(number)) = answers.getValue(number).onSuccess(page)

    private fun clubs(count: Int) = (1L..count).toList()

    private fun assertNumbers(clubs: Iterable<Long>) = clubs.forEach { assertEquals("club $it", it.toInt(), reader[it]?.members) }

    @Test
    fun `the first page of the api takes two of the site's, one at a time`() {
        reader.start()
        reader.readFor(clubs(30))
        assertEquals(listOf(1), asked)

        answer(1)
        //24 of the list and the 3 featured ones that stand among the api's first 30
        assertNumbers(1L..27L)
        assertEquals(setOf(28L, 29L, 30L), reader.awaited)
        assertEquals(listOf(1, 2), asked)

        answer(2)
        assertNumbers(1L..30L)
        assertTrue(reader.awaited.isEmpty())
        assertEquals(listOf(1, 2), asked)
    }

    @Test
    fun `a page that came before the clubs is used for them`() {
        reader.start()
        answer(1)
        assertEquals(listOf(1), asked)
        reader.readFor(clubs(30))
        assertEquals(listOf(1, 2), asked)
    }

    @Test
    fun `the next pages of the api read on where it stopped`() {
        reader.start()
        (30..120 step 30).forEach { count ->
            reader.readFor(clubs(count))
            while (reader.awaited.isNotEmpty()) answer(asked.last())
            assertNumbers(1L..count)
        }
        //114 clubs that are not featured
        assertEquals(listOf(1, 2, 3, 4, 5), asked)
    }

    @Test
    fun `a search has no featured clubs`() {
        reader.start()
        reader.readFor(clubs(20))
        answer(1, page(1, clubs = 20, featured = emptyList()))
        assertNumbers(1L..20L)
        assertEquals(listOf(1), asked)
    }

    @Test
    fun `clubs that the site does not show have no numbers, and nobody waits for them`() {
        val hidden = setOf(3L, 29L, 60L)
        reader.start()
        reader.readFor(clubs(60))
        while (reader.awaited.isNotEmpty()) answer(asked.last(), page(asked.last(), clubs = 60, hidden = hidden))
        assertNumbers((1L..60L) - hidden)
        hidden.forEach { assertNull(reader[it]) }
        assertEquals(listOf(1, 2, 3), asked)
    }

    @Test
    fun `a club that came twice is counted once`() {
        reader.start()
        reader.readFor((1L..27L) + listOf(5L, 6L, 7L))
        answer(1)
        assertTrue(reader.awaited.isEmpty())
        assertEquals(listOf(1), asked)
    }

    @Test
    fun `after a page that failed nothing is read until the user asks`() {
        reader.start()
        reader.readFor(clubs(30))
        answer(1)
        answers.getValue(2).onError(IllegalStateException())
        assertTrue(reader.hasFailed)
        assertNumbers(1L..27L)

        reader.readFor(clubs(60))
        assertEquals(listOf(1, 2), asked)
        assertEquals((28L..60L).toSet() - FEATURED, reader.awaited)
        assertTrue(retryErrors.isEmpty())

        reader.retry()
        assertFalse(reader.hasFailed)
        assertEquals(listOf(1, 2, 2), asked)
        answer(2)
        answer(3)
        assertNumbers(1L..60L)
    }

    @Test
    fun `a retry that fails too is told of`() {
        reader.start()
        reader.readFor(clubs(30))
        answers.getValue(1).onError(IllegalStateException())
        reader.retry()
        answers.getValue(1).onError(IllegalArgumentException())
        assertTrue(reader.hasFailed && retryErrors.single() is IllegalArgumentException)
    }

    @Test
    fun `one that is stopped asks for nothing more`() {
        reader.start()
        reader.readFor(clubs(30))
        reader.stop()
        answer(1)
        assertNull(reader[1])
        assertEquals(listOf(1), asked)
    }
}
