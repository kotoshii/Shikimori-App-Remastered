package com.gnoemes.shikimori.data.network

import com.gnoemes.shikimori.entity.common.data.SitePageResponse
import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * What the site's own pages load, for data that the api does not have. No api: shikimori can change it at any time, so
 * every call here has a check in tools/ that the Live check workflow runs each week.
 */
interface SiteApi {

    /** A page of the forum «Тирлисты», 8 cards; past the last one it has no content. tools/check_tierlists.py */
    @GET("/forum/tierlists/p-{page}.json")
    fun getForumTierlists(@Path("page") page: Int): Single<SitePageResponse>
}
