package com.gnoemes.shikimori.data.network

import com.gnoemes.shikimori.entity.comment.data.CommentCreateRequest
import com.gnoemes.shikimori.entity.comment.data.CommentUpdateRequest
import io.reactivex.Single
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * The comment writes, on the client that never sends a write twice by itself (`@AuthWriteApi`). They
 * give the raw answer, a refusal's too, for `WriteAnswerReader`; the reads stay in [CommentApi].
 */
interface CommentWriteApi {

    //no `frontend`: with it the server answers with the site's HTML instead of JSON
    @POST("/api/comments")
    fun create(@Body request: CommentCreateRequest): Single<Response<ResponseBody>>

    @PATCH("/api/comments/{id}")
    fun update(@Path("id") id: Long, @Body request: CommentUpdateRequest): Single<Response<ResponseBody>>

    @DELETE("/api/comments/{id}")
    fun delete(@Path("id") id: Long): Single<Response<ResponseBody>>
}
