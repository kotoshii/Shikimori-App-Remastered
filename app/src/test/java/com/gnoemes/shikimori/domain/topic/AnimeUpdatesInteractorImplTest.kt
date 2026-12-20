package com.gnoemes.shikimori.domain.topic

import com.gnoemes.shikimori.data.repository.topic.AnimeUpdateRepository
import com.gnoemes.shikimori.entity.anime.domain.Anime
import com.gnoemes.shikimori.entity.anime.domain.AnimeType
import com.gnoemes.shikimori.entity.common.domain.AgeRating
import com.gnoemes.shikimori.entity.common.domain.Image
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.Status
import com.gnoemes.shikimori.entity.topic.domain.AnimeUpdate
import com.gnoemes.shikimori.entity.topic.domain.TopicEvent
import io.reactivex.Single
import io.reactivex.android.plugins.RxAndroidPlugins
import io.reactivex.plugins.RxJavaPlugins
import io.reactivex.schedulers.Schedulers
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/** The api's pages keep 0 to 15 of their 30 rows: how many of them the block and the list read. */
class AnimeUpdatesInteractorImplTest {

    /** [pages]: the ids that are left of each page of the api. */
    private class Repository(private vararg val pages: List<Long>) : AnimeUpdateRepository {

        val asked = mutableListOf<Int>()

        override fun getPage(page: Int): Single<Page<AnimeUpdate>> {
            asked += page
            return Single.just(Page(pages[page - 1].map(::update), isLast = page == pages.size))
        }

        private fun update(id: Long) = AnimeUpdate(
                id,
                Anime(id, "", null, Image(null, null, null, null), "", AnimeType.TV, null, Status.ANONS, 0, 0, null, null),
                TopicEvent.ANONS,
                null,
                DateTime(2026, 12, 20, 12, 0, DateTimeZone.UTC),
                AgeRating.NONE,
                emptyList())
    }

    @Before
    fun runAtOnce() {
        RxJavaPlugins.setIoSchedulerHandler { Schedulers.trampoline() }
        RxAndroidPlugins.setInitMainThreadSchedulerHandler { Schedulers.trampoline() }
    }

    @After
    fun reset() {
        RxJavaPlugins.reset()
        RxAndroidPlugins.reset()
    }

    private fun ids(range: LongRange) = range.toList()

    @Test
    fun `the block reads one page when it has enough rows`() {
        val repository = Repository(ids(1L..15L), ids(16L..20L))

        val newest = AnimeUpdatesInteractorImpl(repository).getNewest(3).blockingGet()

        assertEquals(listOf(1L, 2L, 3L), newest.map { it.id })
        assertEquals(listOf(1), repository.asked)
    }

    @Test
    fun `the block reads on while it has too few rows, but not past three pages`() {
        val repository = Repository(listOf(1L), emptyList(), listOf(2L), listOf(3L))

        val newest = AnimeUpdatesInteractorImpl(repository).getNewest(3).blockingGet()

        assertEquals(listOf(1L, 2L), newest.map { it.id })
        assertEquals(listOf(1, 2, 3), repository.asked)
    }

    @Test
    fun `a page of the list takes whole pages of the api and says where the next one starts`() {
        val repository = Repository(ids(1L..4L), ids(5L..6L), ids(7L..18L), ids(19L..20L))
        val interactor = AnimeUpdatesInteractorImpl(repository)

        val first = interactor.getFrom(1).blockingGet()
        assertEquals(ids(1L..18L), first.items.map { it.id })
        assertEquals(4, first.nextPage)

        val second = interactor.getFrom(4).blockingGet()
        assertEquals(ids(19L..20L), second.items.map { it.id })
        assertNull(second.nextPage)
        assertEquals(listOf(1, 2, 3, 4), repository.asked)
    }

    @Test
    fun `a row that moved to the next page meanwhile is shown once`() {
        val repository = Repository(ids(1L..5L), ids(5L..12L))

        assertEquals(ids(1L..12L), AnimeUpdatesInteractorImpl(repository).getFrom(1).blockingGet().items.map { it.id })
    }
}
