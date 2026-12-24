package com.gnoemes.shikimori.data.network

import io.reactivex.Single
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * What a user does with a topic itself, on the client that never sends a write twice by itself (`@AuthWriteApi`). The
 * answers are raw, a refusal's too, for `WriteAnswerReader`; the reads stay in [TopicApi].
 */
interface TopicWriteApi {

    @DELETE("/api/topics/{id}")
    fun delete(@Path("id") id: Long): Single<Response<ResponseBody>>

    /** The api's own lists keep an ignored topic (live 2026-12-24): `IgnoredTopics`. */
    @POST("/api/v2/topics/{id}/ignore")
    fun ignore(@Path("id") id: Long): Single<Response<ResponseBody>>

    @DELETE("/api/v2/topics/{id}/ignore")
    fun unignore(@Path("id") id: Long): Single<Response<ResponseBody>>

    /** A review's topic goes with it. */
    @DELETE("/api/reviews/{id}")
    fun deleteReview(@Path("id") id: Long): Single<Response<ResponseBody>>
}
