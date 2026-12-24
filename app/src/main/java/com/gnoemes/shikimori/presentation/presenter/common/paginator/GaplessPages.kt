package com.gnoemes.shikimori.presentation.presenter.common.paginator

import com.gnoemes.shikimori.entity.common.domain.Page
import io.reactivex.Single

/**
 * The pages of a list, newest first, that the api cuts by position, as it does comments. When something is deleted from a page
 * that is here already, every older row moves up, and the next page begins further down: the rows in between are on no page that
 * was asked for. The api tells which row the next page begins with ([Page.nextId]). A page without it is loaded together with
 * the one before it again, whose rows older than all that are here come first (P15-T5 Q13).
 *
 * What was written meanwhile moves the rows the other way, and a page repeats some: the screen drops those by their id.
 *
 * @param request a page as the api sends it; the answers come on the thread that calls [load]
 */
class GaplessPages<T>(
        private val request: (page: Int) -> Single<Page<T>>,
        private val idOf: (T) -> Long
) {

    //of the pages that are here
    private var nextId: Long? = null
    private var oldestId: Long? = null

    fun load(page: Int): Single<Page<T>> {
        val awaited = nextId
        val oldest = oldestId
        return request(page)
                .flatMap { loaded ->
                    if (page == FIRST_PAGE || awaited == null || oldest == null || loaded.items.any { idOf(it) == awaited }) Single.just(loaded)
                    else request(page - 1).map { before ->
                        Page(before.items.filter { idOf(it) < oldest } + loaded.items, loaded.isLast, loaded.nextId)
                    }
                }
                .doOnSuccess { if (page == FIRST_PAGE) startFrom(it) else remember(it) }
    }

    /** The list is shown anew from a first page that was loaded apart. */
    fun startFrom(firstPage: Page<T>) {
        oldestId = null
        remember(firstPage)
    }

    private fun remember(page: Page<T>) {
        nextId = page.nextId
        oldestId = (page.items.map(idOf) + listOfNotNull(oldestId)).minOrNull()
    }

    private companion object {
        const val FIRST_PAGE = 1
    }
}
