package com.gnoemes.shikimori.data.network

import com.gnoemes.shikimori.BuildConfig
import com.gnoemes.shikimori.entity.app.data.TokenResponse
import com.gnoemes.shikimori.entity.app.domain.Constants
import io.reactivex.Single
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface AuthApi {
    //a form body: since December 2026 shikimori reads no token fields from the url
    @FormUrlEncoded
    @POST("/oauth/token")
    fun getAccessToken(@Field("grant_type") grantType: String,
                       @Field("client_id") clientId: String = BuildConfig.ShikimoriClientId,
                       @Field("client_secret") clientSecret: String = BuildConfig.ShikimoriClientSecret,
                       @Field("code") code: String? = null,
                       @Field("redirect_uri") redirectUri: String? = Constants.REDIRECT_URI,
                       @Field("refresh_token") refreshToken: String? = null
    ): Single<TokenResponse>
}