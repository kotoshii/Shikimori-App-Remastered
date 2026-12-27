package com.gnoemes.shikimori.presentation.presenter.clubs

import com.gnoemes.shikimori.entity.club.domain.ClubNumbers
import com.gnoemes.shikimori.entity.club.domain.ClubNumbersPage
import com.gnoemes.shikimori.presentation.presenter.base.LoadSlot
import io.reactivex.Single

/**
 * The numbers of one list of clubs. The clubs come from the api, 30 a page; their numbers only from the site's own list, 24 a
 * page. The two are in the same order, but for the site's featured clubs, which stand above its list and not in it. So the
 * site's pages are read one at a time, as far as the clubs of the api go, and joined to them by the clubs' ids.
 *
 * [onChanged]: a page has come or failed. [onRetryFailed]: the one that the user asked for again has failed too.
 */
class ClubNumbersReader(
        private val loadPage: (Int) -> Single<ClubNumbersPage>,
        private val onChanged: () -> Unit,
        private val onRetryFailed: (Throwable) -> Unit
) {

    private val load = LoadSlot()

    private val numbers = HashMap<Long, ClubNumbers>()
    private val featured = HashSet<Long>()

    //the clubs of the site's list itself that its pages had so far
    private var listed = 0

    //null: the site has no more
    private var nextPage: Int? = 1
    private var isReading = false

    private var clubs: List<Long> = emptyList()

    /** A page did not come, and the ones after it are not asked for: [awaited] will stay without numbers until [retry]. */
    var hasFailed = false
        private set

    /** Those of the api's clubs that the site's pages read so far do not reach. */
    val awaited: Set<Long>
        get() =
            if (nextPage == null) emptySet()
            else clubs.asSequence().distinct().filter { it !in featured }.drop(listed).filter { it !in numbers }.toSet()

    /** Null also for a club that the site does not show to this user, or that moved between the two requests. */
    operator fun get(club: Long): ClubNumbers? = numbers[club]

    /** The first page, which every list needs, along with the api's. */
    fun start() = readNext(isRetry = false)

    /** The list goes as far as [clubs] now. */
    fun readFor(clubs: List<Long>) {
        this.clubs = clubs
        readOn()
    }

    fun retry() {
        if (!hasFailed) return
        hasFailed = false
        readNext(isRetry = true)
        onChanged()
    }

    fun stop() = load.dispose()

    private fun readOn() {
        if (!isReading && !hasFailed && awaited.isNotEmpty()) readNext(isRetry = false)
    }

    private fun readNext(isRetry: Boolean) {
        val page = nextPage ?: return
        isReading = true
        load.start {
            loadPage(page).subscribe({ onPageRead(page, it) }, { onPageFailed(it, isRetry) })
        }
    }

    private fun onPageRead(number: Int, page: ClubNumbersPage) {
        isReading = false
        numbers += page.featured
        numbers += page.listed
        featured += page.featured.keys
        listed += page.listed.size
        nextPage = if (page.isLast) null else number + 1
        onChanged()
        readOn()
    }

    private fun onPageFailed(error: Throwable, isRetry: Boolean) {
        isReading = false
        hasFailed = true
        onChanged()
        if (isRetry) onRetryFailed(error)
    }
}
