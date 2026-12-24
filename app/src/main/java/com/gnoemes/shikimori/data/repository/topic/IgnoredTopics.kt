package com.gnoemes.shikimori.data.repository.topic

import android.util.Log
import com.gnoemes.shikimori.data.network.SiteApi
import com.gnoemes.shikimori.data.repository.user.UserRepository
import com.gnoemes.shikimori.utils.network.ShikimoriSiteCookies
import com.google.gson.JsonParser
import io.reactivex.Single
import io.reactivex.schedulers.Schedulers
import okhttp3.ResponseBody
import org.jsoup.Jsoup
import retrofit2.HttpException
import retrofit2.Response
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The topics the user ignores. The api leaves them in its lists and says nowhere which they are. The site takes them out with
 * a script, by the ids that each of its pages has for the user signed in there, and the app does the same (P15-T5 Q22 d).
 *
 * The login on the site can end before the app's. Then, and when the page does not load, the app knows only what it knew before
 * and what was ignored in it. Never an error, as the lists do without this; the screen says so ([takeFailure]).
 */
@Singleton
class IgnoredTopics @Inject constructor(
        private val api: SiteApi,
        private val siteCookies: ShikimoriSiteCookies,
        private val userRepository: UserRepository
) {

    private class Known(val userId: Long, val ids: Set<Long>)

    private var known: Known? = null
    private var running: Single<Set<Long>>? = null

    //the last request, by System.nanoTime
    private var endedAt: Long? = null
    private var hasFailed = false

    /** As the site has them now. One request for all who ask while it runs or right after it, as the homepage's lists do. */
    fun load(): Single<Set<Long>> = Single.defer {
        val userId = userRepository.getSignedInUserId()
        if (userId != null && knows(userId) && hasJustEnded()) Single.just(idsOf(userId)) else joinRequest()
    }

    /** With no request when they are known. */
    fun get(): Single<Set<Long>> = Single.defer {
        val userId = userRepository.getSignedInUserId()
        if (userId == null || knows(userId)) Single.just(idsOf(userId)) else joinRequest()
    }

    /** Whether the last request failed; true once, so only one screen says it. */
    @Synchronized
    fun takeFailure(): Boolean = hasFailed.also { hasFailed = false }

    /** The user has changed it in the app. */
    @Synchronized
    fun set(topicId: Long, isIgnored: Boolean) {
        val userId = userRepository.getSignedInUserId() ?: return
        val ids = idsOf(userId)
        known = Known(userId, if (isIgnored) ids + topicId else ids - topicId)
    }

    @Synchronized
    private fun joinRequest(): Single<Set<Long>> = running ?: request().doFinally(this::onRequestEnd).cache().also {
        running = it
        hasFailed = false
    }

    @Synchronized
    private fun onRequestEnd() {
        running = null
        endedAt = System.nanoTime()
    }

    //a failed one too: the lists do not wait for a second one
    @Synchronized
    private fun hasJustEnded(): Boolean = endedAt?.let { System.nanoTime() - it < JUST_ENDED_NANOS } ?: false

    @Synchronized
    private fun onFailed() {
        hasFailed = true
    }

    private fun request(): Single<Set<Long>> = Single.defer {
        val userId = userRepository.getSignedInUserId()
        val cookies = siteCookies.header()
        when {
            userId == null -> Single.just(emptySet())
            cookies == null -> Single.just(keep(userId, null))
            else -> api.getSmallPage(cookies)
                    .map { readViewer(readPage(it)) }
                    .timeout(WAIT_SECONDS, TimeUnit.SECONDS)
                    .map { viewer ->
                        Log.i(TAG, "the site knows ${if (viewer.id == userId) "the user, who ignores ${viewer.ignoredTopics.size} topics" else "another user or nobody"}")
                        keep(userId, viewer.ignoredTopics.takeIf { viewer.id == userId })
                    }
                    .onErrorReturn {
                        Log.w(TAG, "the ignored topics did not load: $it")
                        onFailed()
                        keep(userId, null)
                    }
        }
    }.subscribeOn(Schedulers.io())

    private fun readPage(response: Response<ResponseBody>): String =
            response.body()?.takeIf { response.isSuccessful }?.string() ?: throw HttpException(response)

    //[loaded]: null when the site did not say. Those known stay, and are not asked for again with every page of a list
    @Synchronized
    private fun keep(userId: Long, loaded: Set<Long>?): Set<Long> =
            (loaded ?: idsOf(userId)).also { known = Known(userId, it) }

    @Synchronized
    private fun knows(userId: Long): Boolean = known?.userId == userId

    @Synchronized
    private fun idsOf(userId: Long?): Set<Long> = known?.takeIf { it.userId == userId }?.ids.orEmpty()

    private companion object {
        const val TAG = "IgnoredTopics"

        /** The lists wait for it, but not longer. */
        const val WAIT_SECONDS = 5L

        val JUST_ENDED_NANOS = TimeUnit.SECONDS.toNanos(2)
    }
}

/** Whom the site made a page for: [id] is null for a guest. */
internal data class SiteViewer(val id: Long?, val ignoredTopics: Set<Long>)

/** [html]: any page of the site. Its `<body>` has the user for the site's scripts, in `data-user`. */
internal fun readViewer(html: String): SiteViewer {
    val user = JsonParser().parse(Jsoup.parse(html).body().attr("data-user"))
    check(user.isJsonObject) { "no user in the page" }
    val ignored = checkNotNull(user.asJsonObject.get("ignored_topics")) { "no ignored topics in the page" }
    return SiteViewer(
            user.asJsonObject.get("id")?.takeUnless { it.isJsonNull }?.asLong,
            ignored.asJsonArray.mapTo(HashSet()) { it.asLong }
    )
}
