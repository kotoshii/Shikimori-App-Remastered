package com.gnoemes.shikimori.data.network

import com.gnoemes.shikimori.entity.club.data.ClubResponse
import com.gnoemes.shikimori.entity.rates.data.RateResponse
import com.gnoemes.shikimori.entity.rates.data.UserRateCreateOrUpdateRequest
import com.gnoemes.shikimori.entity.rates.data.UserRateResponse
import com.gnoemes.shikimori.entity.user.data.*
import io.reactivex.Completable
import io.reactivex.Single
import retrofit2.http.*

interface UserApi {

    @GET("/api/users/whoami")
    fun getCurrentUserBrief(): Single<UserBriefResponse>

    //without a limit the api sends one friend (BUGS #30); at most 100 a page, and no extra row to tell that more follow
    @GET("/api/users/{id}/friends")
    fun getUserFriends(@Path("id") id: Long, @Query("page") page: Int, @Query("limit") limit: Int): Single<List<UserBriefResponse>>

    @GET("/api/users/{id}/anime_rates")
    fun getUserAnimeRates(@Path("id") id: Long,
                          @Query("page") page: Int,
                          @Query("limit") limit: Int,
                          @Query("status") status: String): Single<List<RateResponse>>

    @GET("/api/users/{id}/manga_rates")
    fun getUserMangaRates(@Path("id") id: Long,
                          @Query("page") page: Int,
                          @Query("limit") limit: Int,
                          @Query("status") status: String): Single<List<RateResponse>>

    @GET("/api/v2/user_rates")
    fun getUserRates(@Query("user_id") userId : Long,
                     @Query("target_id") targetId : Long? = null,
                     @Query("target_type") targetType : String? = null,
                     @Query("status") status : String? = null,
                     @Query("page") page : Int? = null,
                     @Query("limit") limit : Int? = null
    ) : Single<List<UserRateResponse>>

    @GET("/api/v2/user_rates/{id}")
    fun getRate(@Path("id") id: Long): Single<UserRateResponse>

    @DELETE("/api/v2/user_rates/{id}")
    fun deleteRate(@Path("id") id: Long): Completable

    @POST("/api/v2/user_rates")
    fun createRate(@Body request: UserRateCreateOrUpdateRequest): Single<UserRateResponse>

    @PATCH("/api/v2/user_rates/{id}")
    fun updateRate(@Path("id") id: Long, @Body request: UserRateCreateOrUpdateRequest): Single<UserRateResponse>

    @POST("/api/v2/user_rates/{id}/increment")
    fun increment(@Path("id") id: Long): Completable

    @GET("/api/users/{id}/favourites")
    fun getUserFavourites(@Path("id") id: Long): Single<FavoriteListResponse>

    @GET("/api/users/{id}/history")
    fun getUserHistory(@Path("id") id: Long, @Query("page") page: Int, @Query("limit") limit: Int): Single<List<UserHistoryResponse>>

    @GET("/api/users/{id}/clubs")
    fun getUserClubs(@Path("id") id: Long): Single<List<ClubResponse>>

    @GET("/api/users/{id}")
    fun getUserProfile(@Path("id") id: Long): Single<UserDetailsResponse>

    //the api answers the full profile; only the brief part is read. A space in the nickname may come as is or as `+`
    @GET("/api/users/{nickname}?is_nickname=1")
    fun getUserByNickname(@Path("nickname") nickname: String): Single<UserBriefResponse>

    //the user search and the comment input's @ list; `search` declared first, so it goes first in the address, as the site
    //sends it
    @GET("/api/users")
    fun searchUsers(@Query("search") search: String, @Query("page") page: Int, @Query("limit") limit: Int): Single<List<UserBriefResponse>>

    @POST("/api/friends/{id}")
    fun addToFriends(@Path("id") id: Long): Completable

    @DELETE("/api/friends/{id}")
    fun deleteFriend(@Path("id") id: Long): Completable

    @POST(" /api/v2/users/{user_id}/ignore")
    fun ignoreUser(@Path("user_id") id: Long): Completable

    @DELETE(" /api/v2/users/{user_id}/ignore")
    fun unignoreUser(@Path("user_id") id: Long): Completable
}