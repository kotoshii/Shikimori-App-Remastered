package com.gnoemes.shikimori.data.network

import com.gnoemes.shikimori.entity.club.data.ClubResponse
import com.gnoemes.shikimori.entity.manga.data.MangaResponse
import io.reactivex.Single
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

interface ClubApi {

    /**
     * Clubs, the latest talked about first, or those with [search] in the name; one more than [limit] while there is a next
     * page. The 18+ and the private ones come only for a signed-in user.
     */
    @GET("/api/clubs")
    fun getClubs(@Query("search") search: String?, @Query("page") page: Int, @Query("limit") limit: Int): Single<List<ClubResponse>>

    /**
     * A club with all its members and pictures: up to 10 MB, and the server takes up to 8 seconds to make it (2026-12-24). So it
     * is read as it comes, and little of it is kept (`ClubReader`). A debug build's log still reads it whole.
     */
    @Streaming
    @GET("/api/clubs/{id}")
    fun getClub(@Path("id") id: Long): Single<ResponseBody>

    /** The ranobe of a club, which [getClub] leaves out: 20 a page, whatever the limit. */
    @GET("/api/clubs/{id}/ranobe")
    fun getRanobe(@Path("id") id: Long): Single<List<MangaResponse>>

    /** The clubs that a club links to: 21 a page, whatever the limit. */
    @GET("/api/clubs/{id}/clubs")
    fun getLinkedClubs(@Path("id") id: Long): Single<List<ClubResponse>>
}
