package com.gnoemes.shikimori.data.network

import io.reactivex.Single
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

/**
 * Picture uploads, on the client that never sends a write twice by itself (`@AuthWriteApi`): a second
 * upload would keep a second copy, and the api has no call to delete one.
 */
interface UserImageApi {

    /** 200 `{id, preview, url, bbcode}`; a refusal is a 422 with a plain array of messages. */
    @Multipart
    @POST("/api/user_images")
    fun upload(@Query("linked_type") linkedType: String,
               @Part image: MultipartBody.Part): Single<Response<ResponseBody>>
}
