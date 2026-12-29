package com.gnoemes.shikimori.data.network

import com.gnoemes.shikimori.entity.common.data.SitePageResponse
import com.gnoemes.shikimori.utils.network.UserAgentInterceptor
import io.reactivex.Single
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap
import retrofit2.http.Url

/**
 * What the site's own pages load, for data that the api does not have. No api: shikimori can change it at any time, so
 * every call here has a check in tools/ that the Live check workflow runs each week.
 */
interface SiteApi {

    /**
     * What a whole [address] answers, on any domain: an address of the api, asked with the app's name as the api is, for the check
     * of a domain that is not in use yet (SiteCheck).
     */
    @Headers(UserAgentInterceptor.USER_AGENT_HEADER + ": " + UserAgentInterceptor.USER_AGENT_CLIENT)
    @GET
    fun getAnswer(@Url address: String): Single<Response<ResponseBody>>

    /**
     * Whom the site knows by the [cookies]: the user, or `null` for nobody. The api's own address, but asked without the app's
     * token, which would name the app's user. tools/check_tierlists.py
     */
    @GET("/api/users/whoami")
    fun whoami(@Header("Cookie") cookies: String): Single<Response<ResponseBody>>

    /**
     * A small page of the site that does not change (5 KB). Like every other one it says whom the site knows by the [cookies],
     * and which topics that user ignores. tools/check_ignored_topics.py
     */
    @GET("/for_right_holders")
    fun getSmallPage(@Header("Cookie") cookies: String): Single<Response<ResponseBody>>

    /**
     * A page of the forum «Тирлисты», 8 cards; past the last one it has no content. The 18+ ones are there only with the
     * [cookies] of a user signed in on the site; null asks as a guest. tools/check_tierlists.py
     */
    @GET("/forum/tierlists/p-{page}.json")
    fun getForumTierlists(@Path("page") page: Int, @Header("Cookie") cookies: String?): Single<SitePageResponse>

    /**
     * A page of the site's list of all tierlists (`/tierlists`), 20 cards; past the last one it is the last one again.
     * [query]: `search`, `order`, `type` and `filled`, as the page's own address takes them; a value that the site does not
     * know is ignored. The 18+ ones, and `filled`, need the [cookies] of a user signed in on the site.
     * tools/check_tierlists.py
     */
    @GET("/tierlists/catalog_page")
    fun getTierlists(
            @Query("page") page: Int,
            @QueryMap query: Map<String, String>,
            @Header("Cookie") cookies: String?
    ): Single<SitePageResponse>

    /**
     * A page of a user's reviews, 5 cards, newest first; the last one has no `postloader`. [nickname] with pluses for its spaces.
     * An 18+ profile answers 403 without the [cookies] of a user signed in on the site. tools/check_reviews.py
     */
    @GET("/{nickname}/reviews/page/{page}.json")
    fun getUserReviews(
            @Path("nickname") nickname: String,
            @Path("page") page: Int,
            @Header("Cookie") cookies: String?
    ): Single<SitePageResponse>

    /**
     * A page of a title's reviews, 8 cards, newest first; past the last one it is the last one again, and that one has no
     * `postloader`. [title]: the path of the title's own page, `animes/z38000-kimetsu-no-yaiba`; by the id alone the site does not
     * find those with a letter there. [opinion]: `/positive`, `/neutral`, `/negative`, or empty for all of them. An 18+ title answers
     * 403 without the [cookies] of a user signed in on the site. tools/check_reviews.py
     */
    @GET("/{title}/reviews{opinion}/page/{page}.json")
    fun getTitleReviews(
            @Path("title", encoded = true) title: String,
            @Path("opinion", encoded = true) opinion: String,
            @Path("page") page: Int,
            @Header("Cookie") cookies: String?
    ): Single<SitePageResponse>

    /**
     * A page of the site's list of clubs, 24 of them, the latest talked about first, or those with [search] in the name. The first
     * page of all clubs has the 6 featured ones above them; past the last page there is no content. The 18+ and the private ones
     * are there only with the [cookies] of a user signed in on the site; null asks as a guest. tools/check_clubs.py
     */
    @GET("/clubs/p-{page}.json")
    fun getClubs(@Path("page") page: Int, @Query("search") search: String?, @Header("Cookie") cookies: String?): Single<SitePageResponse>

    /**
     * The card of one topic, by its [id]; no content for a topic that is not there, or that the site does not show to a guest without
     * the [cookies] of a user signed in there. tools/check_own_titles.py
     */
    @GET("/topics/chosen/{id}")
    fun getTopic(@Path("id") id: Long, @Header("Cookie") cookies: String?): Single<SitePageResponse>

    /**
     * The page of a tierlist with one user's board, empty when that user has not filled it. The site sends it on to the
     * page's full address. An 18+ one answers 403 without the [cookies] of a user signed in on the site.
     */
    @GET("/tierlists/{id}/{userId}")
    fun getTierlist(
            @Path("id") id: Long,
            @Path("userId") userId: Long,
            @Header("Cookie") cookies: String?
    ): Single<Response<ResponseBody>>

    /** The tierlist's own page: a guest's board, an empty one. The rest is as in the page with a user's board. */
    @GET("/tierlists/{id}")
    fun getTierlist(@Path("id") id: Long, @Header("Cookie") cookies: String?): Single<Response<ResponseBody>>

    /** Those who have filled a tierlist, 60 a page; past the last page it is the last one again. */
    @GET("/tierlists/{id}/fillers")
    fun getTierlistFillers(
            @Path("id") id: Long,
            @Query("page") page: Int,
            @Header("Cookie") cookies: String?
    ): Single<Response<ResponseBody>>
}
