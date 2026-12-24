package com.gnoemes.shikimori.data.network

import com.gnoemes.shikimori.entity.report.data.ReportRequest
import io.reactivex.Single
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * The reports to the site's moderators, on the client that never sends a write twice by itself (`@AuthWriteApi`). The site's
 * own pages send a comment's to `/api/v3`; this address, the documented one, works with the app's login (live 2026-12-24).
 */
interface AbuseApi {

    @POST("/api/v2/abuse_requests/{kind}")
    fun send(@Path("kind") kind: String, @Body request: ReportRequest): Single<Response<ResponseBody>>
}
