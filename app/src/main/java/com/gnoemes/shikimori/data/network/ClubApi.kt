package com.gnoemes.shikimori.data.network

import com.gnoemes.shikimori.entity.anime.data.AnimeResponse
import com.gnoemes.shikimori.entity.club.data.ClubPictureResponse
import com.gnoemes.shikimori.entity.club.data.ClubResponse
import com.gnoemes.shikimori.entity.manga.data.MangaResponse
import com.gnoemes.shikimori.entity.roles.data.CharacterResponse
import com.gnoemes.shikimori.entity.user.data.UserBriefResponse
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

    //the titles and the characters: 20 a page, whatever the limit

    @GET("/api/clubs/{id}/animes")
    fun getAnimes(@Path("id") id: Long, @Query("page") page: Int): Single<List<AnimeResponse>>

    /** Without the ranobe. */
    @GET("/api/clubs/{id}/mangas")
    fun getMangas(@Path("id") id: Long, @Query("page") page: Int): Single<List<MangaResponse>>

    /** The ranobe of a club, which [getClub] leaves out. */
    @GET("/api/clubs/{id}/ranobe")
    fun getRanobe(@Path("id") id: Long, @Query("page") page: Int): Single<List<MangaResponse>>

    @GET("/api/clubs/{id}/characters")
    fun getCharacters(@Path("id") id: Long, @Query("page") page: Int): Single<List<CharacterResponse>>

    /** The clubs that a club links to: 21 a page, whatever the limit. */
    @GET("/api/clubs/{id}/clubs")
    fun getLinkedClubs(@Path("id") id: Long, @Query("page") page: Int): Single<List<ClubResponse>>

    /** The newest first; 100 a page at most, and one more while there is a next page. */
    @GET("/api/clubs/{id}/members")
    fun getMembers(@Path("id") id: Long, @Query("page") page: Int, @Query("limit") limit: Int): Single<List<UserBriefResponse>>

    /** As [getMembers]. */
    @GET("/api/clubs/{id}/images")
    fun getPictures(@Path("id") id: Long, @Query("page") page: Int, @Query("limit") limit: Int): Single<List<ClubPictureResponse>>
}
