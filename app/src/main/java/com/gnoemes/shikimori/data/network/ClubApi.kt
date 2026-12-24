package com.gnoemes.shikimori.data.network

import io.reactivex.Single
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Streaming

interface ClubApi {

    /**
     * A club with all its members and pictures: up to 10 MB, and the server takes up to 8 seconds to make it (2026-12-24). So it
     * is read as it comes, and only as far as needed (`ClubAccessReader`). A debug build's log still reads it whole.
     */
    @Streaming
    @GET("/api/clubs/{id}")
    fun getClub(@Path("id") id: Long): Single<ResponseBody>
}
