package com.gnoemes.shikimori.domain.topic

import com.gnoemes.shikimori.data.repository.topic.AnimeUpdateRepository
import com.gnoemes.shikimori.entity.topic.domain.AnimeUpdate
import com.gnoemes.shikimori.entity.topic.domain.AnimeUpdates
import com.gnoemes.shikimori.utils.applyErrorHandlerAndSchedulers
import io.reactivex.Single
import javax.inject.Inject

class AnimeUpdatesInteractorImpl @Inject constructor(
        private val repository: AnimeUpdateRepository
) : AnimeUpdatesInteractor {

    override fun getNewest(count: Int): Single<List<AnimeUpdate>> =
            load(1, count, maxPages = BLOCK_PAGES)
                    .map { it.items.take(count) }
                    .applyErrorHandlerAndSchedulers()

    override fun getFrom(from: Int): Single<AnimeUpdates> =
            load(from, LIST_ROWS, maxPages = Int.MAX_VALUE).applyErrorHandlerAndSchedulers()

    //page after page until there are [count] of them, the api has no more or [maxPages] are read
    private fun load(page: Int, count: Int, maxPages: Int): Single<AnimeUpdates> =
            repository.getPage(page).flatMap { found ->
                val nextPage = if (found.isLast) null else page + 1
                if (nextPage == null || found.items.size >= count || maxPages == 1) Single.just(AnimeUpdates(found.items, nextPage))
                else load(nextPage, count - found.items.size, maxPages - 1).map { more ->
                    //a new row moves the others down meanwhile: the last one of a page is also the first of the next
                    AnimeUpdates((found.items + more.items).distinctBy { it.id }, more.nextPage)
                }
            }

    private companion object {
        const val LIST_ROWS = 10
        const val BLOCK_PAGES = 3
    }
}
