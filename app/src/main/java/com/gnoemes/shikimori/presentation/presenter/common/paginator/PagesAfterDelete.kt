package com.gnoemes.shikimori.presentation.presenter.common.paginator

import com.gnoemes.shikimori.entity.common.domain.Page
import io.reactivex.Single

/**
 * The pages of a list that the server cuts by position, as the site does, for a list that is told when a row of it is deleted
 * ([GaplessPages] finds it out by itself, from an api that says which row the next page begins with). Every later row then moves up
 * by one, and the first one that is not here yet is now on the page before the next one. So after a delete the next page is asked for
 * together with that one, once; the screen drops the rows that it has already by their id.
 *
 * @param request a page as the server sends it; the answers come on the thread that calls [load]
 */
class PagesAfterDelete<T>(private val request: (page: Int) -> Single<Page<T>>) {

    //the deleted rows that a load has made up for already
    private val closed = HashSet<Long>()

    /** Of the rows that are here: [gone] are deleted, [running] is what the server was asked to delete and may delete at any moment. */
    fun load(page: Int, gone: Set<Long>, running: Set<Long>): Single<Page<T>> = when {
        page == FIRST_PAGE -> request(page).doOnSuccess { closed.clear() }
        (gone + running - closed).isEmpty() -> request(page)
        //one after the other, the next page first: a row that goes between the two requests then hides no other
        else -> request(page)
                .flatMap { next -> request(page - 1).map { before -> Page(before.items + next.items, next.isLast) } }
                .doOnSuccess { closed += gone }
    }

    private companion object {
        const val FIRST_PAGE = 1
    }
}
