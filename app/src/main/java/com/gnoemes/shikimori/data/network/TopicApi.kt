package com.gnoemes.shikimori.data.network

import com.gnoemes.shikimori.entity.forum.data.ForumResponse
import com.gnoemes.shikimori.entity.topic.data.AnimeUpdateResponse
import com.gnoemes.shikimori.entity.topic.data.TopicResponse
import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TopicApi {

    //no forum: every forum. A lookup by linked_type/linked_id sends none: the api filters by the forum it is
    //given, and old critiques' topics sit in offtopic (API_COVERAGE.md §5.5)
    @GET("/api/topics")
    fun getList(@Query("page") page: Int,
                @Query("limit") limit: Int,
                @Query("forum") forum: String?,
                @Query("linked_type") linkedType: String? = null,
                @Query("linked_id") linkedId: Long? = null
    ): Single<List<TopicResponse>>

    /** The topics with the most comments in the last 24 hours. At most 10, with no pages and no extra row. */
    @GET("/api/topics/hot")
    fun getHot(@Query("limit") limit: Int): Single<List<TopicResponse>>

    /** What happened to titles, the newest first: new episodes, announcements, starts and ends. At most 30, and one extra row. */
    @GET("/api/topics/updates")
    fun getUpdates(@Query("page") page: Int, @Query("limit") limit: Int): Single<List<AnimeUpdateResponse>>

    /** The topics of a club's collections: 4 a page, whatever the limit, each with its whole text. */
    @GET("/api/clubs/{id}/collections")
    fun getClubCollections(@Path("id") clubId: Long, @Query("page") page: Int): Single<List<TopicResponse>>

    @GET("/api/topics/{id}")
    fun getDetails(@Path("id") id: Long): Single<TopicResponse>

    @GET("/api/forums")
    fun getForums(): Single<List<ForumResponse>>

    @GET("/api/animes/{id}/topics")
    fun getAnimeEpisodeTopic(
            @Path("id") id: Long,
            @Query("episode") episode: Int
    ): Single<List<TopicResponse>>

}