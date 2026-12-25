package com.gnoemes.shikimori.data.repository.topic

import com.gnoemes.shikimori.data.network.SiteApi
import com.gnoemes.shikimori.data.repository.common.SiteLogin
import io.reactivex.Single
import org.jsoup.Jsoup
import javax.inject.Inject

/**
 * The title that its author gave to a topic with a link. The api calls such a topic by the name of what it is linked to
 * (API_COVERAGE.md §5.2), so a change of the topic would write that name over the title. The site has the title in its card of
 * the topic (P15-T6 Q8 a).
 */
class OwnTopicTitles @Inject constructor(
        private val api: SiteApi,
        private val siteLogin: SiteLogin
) {

    //as a guest, and with the user's login only where a guest gets nothing: a topic about an 18+ title
    fun get(id: Long): Single<String> = load(id, null).onErrorResumeNext { e: Throwable ->
        val cookies = if (e is NoTopicCardException) siteLogin.cookies() else null
        if (cookies == null) Single.error(e) else load(id, cookies)
    }

    private fun load(id: Long, cookies: String?): Single<String> = api.getTopic(id, cookies).map { page ->
        val card = page.content
        if (card.isNullOrBlank()) throw NoTopicCardException()
        checkNotNull(readOwnTitle(card)) { "no title in the card of the topic $id" }
    }

    /** The site has no such topic, or not for this user. */
    private class NoTopicCardException : IllegalStateException("the site gives no card of the topic")
}

/** [card]: the site's card of one topic. The title is in the data for search engines, as the author typed it. */
internal fun readOwnTitle(card: String): String? =
        Jsoup.parseBodyFragment(card).select("article meta[itemprop=headline]").first()?.attr("content")?.takeIf { it.isNotBlank() }
