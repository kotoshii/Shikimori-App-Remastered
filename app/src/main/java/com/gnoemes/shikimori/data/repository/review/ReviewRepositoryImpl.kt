package com.gnoemes.shikimori.data.repository.review

import com.gnoemes.shikimori.data.local.topic.WrittenTopics
import com.gnoemes.shikimori.data.network.SiteApi
import com.gnoemes.shikimori.data.network.TopicWriteApi
import com.gnoemes.shikimori.data.repository.common.SiteLogin
import com.gnoemes.shikimori.data.repository.common.WriteAnswerReader
import com.gnoemes.shikimori.data.repository.review.converter.ReviewCardsConverter
import com.gnoemes.shikimori.data.repository.topic.IgnoredTopics
import com.gnoemes.shikimori.entity.app.domain.exceptions.CensoredPageException
import com.gnoemes.shikimori.entity.common.data.SitePageResponse
import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.entity.common.domain.WriteResult
import com.gnoemes.shikimori.entity.review.data.ReviewBody
import com.gnoemes.shikimori.entity.review.data.ReviewWriteRequest
import com.gnoemes.shikimori.entity.review.domain.OwnReview
import com.gnoemes.shikimori.entity.review.domain.ReviewCard
import com.gnoemes.shikimori.entity.review.domain.ReviewOpinion
import com.gnoemes.shikimori.entity.review.domain.ReviewedTitle
import com.gnoemes.shikimori.entity.review.domain.TitleReview
import com.gnoemes.shikimori.entity.review.domain.TitleReviews
import com.gnoemes.shikimori.utils.network.isCensoredPage
import io.reactivex.Maybe
import io.reactivex.Single
import io.reactivex.functions.BiFunction
import okhttp3.HttpUrl
import org.joda.time.DateTime
import retrofit2.HttpException
import javax.inject.Inject

class ReviewRepositoryImpl @Inject constructor(
        private val api: SiteApi,
        private val converter: ReviewCardsConverter,
        private val siteLogin: SiteLogin,
        private val ignored: IgnoredTopics,
        private val writeApi: TopicWriteApi,
        private val reader: WriteAnswerReader,
        private val written: WrittenTopics
) : ReviewRepository {

    //as a guest, and with the user's login only where a guest is refused, as a tierlist
    override fun getCard(id: Long, authorNickname: String, dateCreated: DateTime): Maybe<ReviewCard> {
        val find = { cookies: String? -> findReview(id, dateCreated) { page -> getAuthorPage(authorNickname, page, cookies) } }
        return find(null).onErrorResumeNext { e: Throwable ->
            val cookies = if (e is CensoredPageException) siteLogin.cookies() else null
            if (cookies == null) Maybe.error(e) else find(cookies)
        }
    }

    //a name's spaces are pluses in the site's addresses
    private fun getAuthorPage(nickname: String, page: Int, cookies: String?): Single<Page<ReviewCard>> =
            readPage(api.getUserReviews(nickname.replace(' ', '+'), page, cookies), converter::convert)

    //the first page as a guest too, the next ones as the first one was read
    override fun getTitleReviews(titleUrl: String, opinion: ReviewOpinion?, page: Int, isCensored: Boolean): Single<TitleReviews> {
        val load = { cookies: String? -> getTitlePage(titleUrl, opinion, page, cookies).map { TitleReviews(it, isCensored = cookies != null) } }
        if (isCensored && page > 1) return Single.defer { load(siteLogin.cookies()) }
        return load(null).onErrorResumeNext { e: Throwable ->
            val cookies = if (e is CensoredPageException) siteLogin.cookies() else null
            if (cookies == null) Single.error(e) else load(cookies)
        }
    }

    //which topics the user ignores is asked anew with the first page, as in the lists of topics (TopicRepositoryImpl)
    private fun getTitlePage(titleUrl: String, opinion: ReviewOpinion?, page: Int, cookies: String?): Single<Page<TitleReview>> = Single.zip(
            if (page == 1) ignored.load() else ignored.get(),
            readPage(api.getTitleReviews(pathOf(titleUrl), opinion?.let { "/${it.key}" }.orEmpty(), page, cookies), converter::convertTitleReviews),
            BiFunction { ids, reviews -> reviews.map { rows -> rows.filterNot { it.topicId in ids } } }
    )

    override fun create(title: ReviewedTitle, opinion: ReviewOpinion, body: String): Single<WriteResult<Long>> {
        val isAnime = title.type == Type.ANIME
        val review = ReviewBody(title.id.takeIf { isAnime }, title.id.takeUnless { isAnime }, opinion, body)
        return writeApi.createReview(ReviewWriteRequest(review))
                .map { reader.read(it, reader::savedId) }
                .doOnSuccess { if (it is WriteResult.Done) written.addReview(title, opinion) }
                .onErrorReturn(reader::failed)
    }

    override fun update(review: OwnReview, opinion: ReviewOpinion?, body: String): Single<WriteResult<Long>> =
            writeApi.updateReview(review.id, ReviewWriteRequest(ReviewBody(opinion = opinion, body = body)))
                    .map { reader.read(it, reader::savedId) }
                    .doOnSuccess { if (it is WriteResult.Done) written.addReviewChange(review, opinion) }
                    .onErrorReturn(reader::failed)

    //only the path: the user's login goes to no other host
    private fun pathOf(url: String): String =
            checkNotNull(HttpUrl.parse(url)) { "no address of the title: $url" }.encodedPath().removePrefix("/")

    private fun <T> readPage(request: Single<SitePageResponse>, convert: (html: String?) -> List<T>): Single<Page<T>> =
            request
                    .onErrorResumeNext { e: Throwable ->
                        Single.error(if (e is HttpException && e.response().isCensoredPage()) CensoredPageException() else e)
                    }
                    .map { Page(convert(it.content), isLast = it.postloader.isNullOrBlank()) }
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
