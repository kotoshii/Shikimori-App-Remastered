package com.gnoemes.shikimori.di.app.module.network;

import com.gnoemes.shikimori.di.app.annotations.BaseHttpClient;
import com.gnoemes.shikimori.di.app.annotations.SiteApi;
import com.gnoemes.shikimori.utils.network.ShikimoriRateLimiter;
import com.gnoemes.shikimori.utils.network.SiteAddress;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Converter;
import retrofit2.Retrofit;

/**
 * The site's own pages, for the little that the api lacks. No token, as the pages do not know it; a call that needs the
 * site's own login sends its cookies itself (ShikimoriSiteCookies). The User-Agent is OkHttp's own, without the app's
 * name: only the api asks for that one.
 */
@Module
public interface SiteNetworkModule {

    @Provides
    @Singleton
    @SiteApi
    static OkHttpClient provideOkHttpClient(@BaseHttpClient OkHttpClient base,
                                            HttpLoggingInterceptor interceptor,
                                            ShikimoriRateLimiter rateLimiter) {
        return base.newBuilder()
                //the same limiter as the api's clients: one queue for the whole host
                .addInterceptor(rateLimiter)
                .addInterceptor(interceptor)
                .build();
    }

    @Provides
    @Singleton
    @SiteApi
    static Retrofit provideRetrofit(Retrofit.Builder builder, Converter.Factory factory, @SiteApi OkHttpClient client) {
        return builder
                .client(client)
                .addConverterFactory(factory)
                .baseUrl(SiteAddress.getUrl())
                .build();
    }

    @Provides
    @Singleton
    static com.gnoemes.shikimori.data.network.SiteApi bindSiteApi(@SiteApi Retrofit retrofit) {
        return retrofit.create(com.gnoemes.shikimori.data.network.SiteApi.class);
    }
}
