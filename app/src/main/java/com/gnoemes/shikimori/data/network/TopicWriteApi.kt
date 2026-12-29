package com.gnoemes.shikimori.data.network

import com.gnoemes.shikimori.entity.review.data.ReviewWriteRequest
import com.gnoemes.shikimori.entity.topic.data.TopicCreateRequest
import io.reactivex.Single
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * What a user does with a topic itself, on the client that never sends a write twice by itself (`@AuthWriteApi`). The
 * answers are raw, a refusal's too, for `WriteAnswerReader`; the reads stay in [TopicApi].
 */
interface TopicWriteApi {

    @POST("/api/topics")
    fun create(@Body request: TopicCreateRequest): Single<Response<ResponseBody>>

    /** `{"topic": {...}}`, written by the caller: a null in it means something, and the app's Gson leaves nulls out. */
    @PATCH("/api/topics/{id}")
    fun update(@Path("id") id: Long, @Body request: RequestBody): Single<Response<ResponseBody>>

    @DELETE("/api/topics/{id}")
    fun delete(@Path("id") id: Long): Single<Response<ResponseBody>>

    /** The api's own lists keep an ignored topic (live 2026-12-24): `IgnoredTopics`. */
    @POST("/api/v2/topics/{id}/ignore")
    fun ignore(@Path("id") id: Long): Single<Response<ResponseBody>>

    @DELETE("/api/v2/topics/{id}/ignore")
    fun unignore(@Path("id") id: Long): Single<Response<ResponseBody>>

    /** 200 and the review; at once in the site's list (live 2026-12-29). */
    @POST("/api/reviews")
    fun createReview(@Body request: ReviewWriteRequest): Single<Response<ResponseBody>>

    @PATCH("/api/reviews/{id}")
    fun updateReview(@Path("id") id: Long, @Body request: ReviewWriteRequest): Single<Response<ResponseBody>>

    /** A review's topic goes with it. */
    @DELETE("/api/reviews/{id}")
    fun deleteReview(@Path("id") id: Long): Single<Response<ResponseBody>>
}
