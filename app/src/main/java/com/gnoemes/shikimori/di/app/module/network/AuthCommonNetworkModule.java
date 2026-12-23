package com.gnoemes.shikimori.di.app.module.network;

import com.gnoemes.shikimori.BuildConfig;
import com.gnoemes.shikimori.di.app.annotations.AuthCommonApi;
import com.gnoemes.shikimori.di.app.annotations.AuthWriteApi;
import com.gnoemes.shikimori.di.app.annotations.BaseHttpClient;
import com.gnoemes.shikimori.utils.network.MissingPosterInterceptor;
import com.gnoemes.shikimori.utils.network.ShikiAuthenticator;
import com.gnoemes.shikimori.utils.network.ShikimoriRateLimiter;
import com.gnoemes.shikimori.utils.network.TokenInterceptor;
import com.gnoemes.shikimori.utils.network.UserAgentInterceptor;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Converter;
import retrofit2.Retrofit;

@Module
public interface AuthCommonNetworkModule {

    @Provides
    @Singleton
    @AuthCommonApi
    static OkHttpClient provideOkHttpClient(@BaseHttpClient OkHttpClient base,
                                            HttpLoggingInterceptor interceptor,
                                            UserAgentInterceptor userAgentInterceptor,
                                            ShikiAuthenticator authenticator,
                                            TokenInterceptor tokenInterceptor,
                                            MissingPosterInterceptor missingPosterInterceptor,
                                            ShikimoriRateLimiter rateLimiter) {
        return base.newBuilder()
                .authenticator(authenticator)
                //outermost, so it only ever sees the final body of an already re-authenticated call
                .addInterceptor(missingPosterInterceptor)
                .addInterceptor(rateLimiter)
                .addInterceptor(tokenInterceptor)
                .addInterceptor(userAgentInterceptor)
                .addInterceptor(interceptor)
                .build();
    }

    @Provides
    @Singleton
    @AuthCommonApi
    static Retrofit provideRetrofit(Retrofit.Builder builder, Converter.Factory factory, @AuthCommonApi OkHttpClient client) {
        return builder
                .client(client)
                .addConverterFactory(factory)
                .baseUrl(BuildConfig.ShikimoriBaseUrl)
                .build();
    }

    /**
     * The signed-in client for writes: a comment, an edit, an upload. OkHttp sends a request again by
     * itself when a reused connection breaks, also after the body went out, so a comment the server
     * already saved could be posted twice. Here it never does: a failed write shows the failure, and
     * the user sends it again (P15-T1 spec §4.1). A 408 then reaches the caller as the answer. The 429
     * and 401 re-sends stay: shikimori refuses both before it handles the request.
     */
    @Provides
    @Singleton
    @AuthWriteApi
    static OkHttpClient provideWriteOkHttpClient(@AuthCommonApi OkHttpClient client) {
        return client.newBuilder()
                .retryOnConnectionFailure(false)
                .build();
    }

    @Provides
    @Singleton
    @AuthWriteApi
    static Retrofit provideWriteRetrofit(Retrofit.Builder builder, Converter.Factory factory, @AuthWriteApi OkHttpClient client) {
        return builder
                .client(client)
                .addConverterFactory(factory)
                .baseUrl(BuildConfig.ShikimoriBaseUrl)
                .build();
    }
}
