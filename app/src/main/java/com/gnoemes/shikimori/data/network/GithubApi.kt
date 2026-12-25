package com.gnoemes.shikimori.data.network

import com.gnoemes.shikimori.entity.app.data.GithubReleaseResponse
import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path

interface GithubApi {

    @GET("repos/kotoshii/Shikimori-App-Remastered/releases/latest")
    fun getLatestRelease(): Single<GithubReleaseResponse>

    /** The release of one version, by its tag (`v0.10.6`); 404 when that version was not released. */
    @GET("repos/kotoshii/Shikimori-App-Remastered/releases/tags/v{version}")
    fun getRelease(@Path("version") version: String): Single<GithubReleaseResponse>
}
