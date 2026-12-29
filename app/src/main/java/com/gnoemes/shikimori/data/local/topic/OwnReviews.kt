package com.gnoemes.shikimori.data.local.topic

import com.gnoemes.shikimori.entity.review.domain.ReviewedTitle
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Which of the open lists of a title's reviews have the user's own one in them. The server takes one review of a title from a user, so while
 * one of the lists has it, none of that title's offers to write another. Asked of what is loaded, not remembered: a review can go on the
 * site too, and a list that loads anew then lets go of it.
 */
@Singleton
class OwnReviews @Inject constructor() {

    private val lists = BehaviorSubject.createDefault<Map<Any, Own>>(emptyMap())

    /** The user's own review of [title] in [list] is [id]; null for a list that has none, or that is gone. */
    @Synchronized
    fun set(list: Any, title: ReviewedTitle, id: Long?) {
        val now = lists.value.orEmpty()
        val own = id?.let { Own(title, it) }
        if (now[list] != own) lists.onNext(if (own == null) now - list else now + (list to own))
    }

    fun of(title: ReviewedTitle): Set<Long> = lists.value.orEmpty().values.filter { it.title == title }.map { it.id }.toSet()

    /** [of] for one title: as it is now, and at every change, on the thread that made it. */
    fun changes(title: ReviewedTitle): Observable<Set<Long>> = lists.map { of(title) }.distinctUntilChanged()

    private data class Own(val title: ReviewedTitle, val id: Long)
}
