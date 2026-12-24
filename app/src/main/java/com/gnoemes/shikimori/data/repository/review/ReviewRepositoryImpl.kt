package com.gnoemes.shikimori.data.repository.review

import com.gnoemes.shikimori.data.network.SiteApi
import com.gnoemes.shikimori.data.repository.common.SiteLogin
import com.gnoemes.shikimori.data.repository.review.converter.ReviewCardsConverter
import com.gnoemes.shikimori.entity.app.domain.exceptions.CensoredPageException
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.review.domain.ReviewCard
import com.gnoemes.shikimori.utils.network.isCensoredPage
import io.reactivex.Maybe
import io.reactivex.Single
import org.joda.time.DateTime
import retrofit2.HttpException
import javax.inject.Inject

class ReviewRepositoryImpl @Inject constructor(
        private val api: SiteApi,
        private val converter: ReviewCardsConverter,
        private val siteLogin: SiteLogin
) : ReviewRepository {

    //as a guest, and with the user's login only where a guest is refused, as a tierlist
    override fun getCard(id: Long, authorNickname: String, dateCreated: DateTime): Maybe<ReviewCard> {
        val find = { cookies: String? -> findReview(id, dateCreated) { page -> getAuthorPage(authorNickname, page, cookies) } }
        return find(null)
                .whenClosed { siteLogin.cookies()?.let(find) ?: Maybe.empty() }
                //18+ is off in the user's settings on the site, or the login there has ended
                .whenClosed { Maybe.empty() }
    }

    private fun Maybe<ReviewCard>.whenClosed(next: () -> Maybe<ReviewCard>): Maybe<ReviewCard> =
            onErrorResumeNext { e: Throwable -> if (e is CensoredPageException) next() else Maybe.error(e) }

    //a name's spaces are pluses in the site's addresses
    private fun getAuthorPage(nickname: String, page: Int, cookies: String?): Single<Page<ReviewCard>> =
            api.getUserReviews(nickname.replace(' ', '+'), page, cookies)
                    .onErrorResumeNext { e: Throwable ->
                        Single.error(if (e is HttpException && e.response().isCensoredPage()) CensoredPageException() else e)
                    }
                    .map { Page(converter.convert(it.content), isLast = it.postloader.isNullOrBlank()) }
}

/**
 * Looks for the review [id] of [date] in its author's list, which goes from the newest to the oldest: in the pages 1, 2, 4, 8… until
 * one is too old, then in the middle of what is left. The 25th page takes 10 requests. By the date, not the id: a comment that was
 * made a review keeps its date.
 *
 * [newer]: the last page known to be before the review's, [older]: the first one known to be after it.
 */
internal fun findReview(id: Long, date: DateTime, newer: Int = 0, older: Int = PAGES_END, load: (page: Int) -> Single<Page<ReviewCard>>): Maybe<ReviewCard> {
    val page = minOf(maxOf(newer * 2, 1), (newer + older) / 2)
    if (page == newer) return Maybe.empty()
    return load(page).flatMapMaybe { reviews ->
        val found = reviews.items.find { it.id == id }
        //none past the end of the list
        val isNewer = reviews.items.lastOrNull()?.dateCreated?.isAfter(date) == true
        when {
            found != null -> Maybe.just(found)
            isNewer && reviews.isLast -> Maybe.empty()
            isNewer -> findReview(id, date, page, older, load)
            else -> findReview(id, date, newer, page, load)
        }
    }
}

/** More pages than any author has: 20 thousand reviews. */
internal const val PAGES_END = 4096
