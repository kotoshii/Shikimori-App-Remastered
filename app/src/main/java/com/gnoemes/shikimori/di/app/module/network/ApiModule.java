package com.gnoemes.shikimori.di.app.module.network;

import com.gnoemes.shikimori.data.network.AbuseApi;
import com.gnoemes.shikimori.data.network.AnimeApi;
import com.gnoemes.shikimori.data.network.AuthApi;
import com.gnoemes.shikimori.data.network.CalendarApi;
import com.gnoemes.shikimori.data.network.ClubApi;
import com.gnoemes.shikimori.data.network.CommentApi;
import com.gnoemes.shikimori.data.network.CommentWriteApi;
import com.gnoemes.shikimori.data.network.MangaApi;
import com.gnoemes.shikimori.data.network.ShikiEditorApi;
import com.gnoemes.shikimori.data.network.ShikicinemaVideoApi;
import com.gnoemes.shikimori.data.network.RolesApi;
import com.gnoemes.shikimori.data.network.TopicApi;
import com.gnoemes.shikimori.data.network.TopicWriteApi;
import com.gnoemes.shikimori.data.network.UserApi;
import com.gnoemes.shikimori.data.network.UserImageApi;
import com.gnoemes.shikimori.data.network.VideoApi;
import com.gnoemes.shikimori.di.app.annotations.AuthCommonApi;
import com.gnoemes.shikimori.di.app.annotations.AuthWriteApi;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import retrofit2.Retrofit;

@Module(includes = {RetrofitModule.class, CommonNetworkModule.class, VideoNetworkModule.class,
        AuthCommonNetworkModule.class, GraphqlNetworkModule.class,
        GithubNetworkModule.class, SiteNetworkModule.class})
public interface ApiModule {

    @Singleton
    @Provides
    static CalendarApi bindCalendarApi(Retrofit retrofit) {
        return retrofit.create(CalendarApi.class);
    }

    @Singleton
    @Provides
    static AnimeApi bindAnimesApi(@AuthCommonApi Retrofit retrofit) {
        return retrofit.create(AnimeApi.class);
    }

    @Singleton
    @Provides
    static VideoApi bindVideoApi(@com.gnoemes.shikimori.di.app.annotations.VideoApi Retrofit retrofit) {
        return retrofit.create(VideoApi.class);
    }

    @Singleton
    @Provides
    static ShikicinemaVideoApi bindShikicinemaVideoApi(@com.gnoemes.shikimori.di.app.annotations.ShikicinemaVideoApi Retrofit retrofit) {
        return retrofit.create(ShikicinemaVideoApi.class);
    }

    @Singleton
    @Provides
    static AuthApi bindAuthApi(Retrofit retrofit) {
        return retrofit.create(AuthApi.class);
    }

    @Singleton
    @Provides
    static UserApi bindUserApi(@AuthCommonApi Retrofit retrofit) {
        return retrofit.create(UserApi.class);
    }

    @Singleton
    @Provides
    //with the token: the api answers a guest 404 for the comments of 18+ and private clubs' topics, so
    //without it their members could not read them either (BUGS #116)
    static CommentApi bindCommentsApi(@AuthCommonApi Retrofit retrofit) {
        return retrofit.create(CommentApi.class);
    }

    @Singleton
    @Provides
    static CommentWriteApi bindCommentWriteApi(@AuthWriteApi Retrofit retrofit) {
        return retrofit.create(CommentWriteApi.class);
    }

    @Singleton
    @Provides
    static TopicWriteApi bindTopicWriteApi(@AuthWriteApi Retrofit retrofit) {
        return retrofit.create(TopicWriteApi.class);
    }

    @Singleton
    @Provides
    static AbuseApi bindAbuseApi(@AuthWriteApi Retrofit retrofit) {
        return retrofit.create(AbuseApi.class);
    }

    @Singleton
    @Provides
    //with the token: the user's own role in the club comes only to a signed-in one
    static ClubApi bindClubApi(@AuthCommonApi Retrofit retrofit) {
        return retrofit.create(ClubApi.class);
    }

    @Singleton
    @Provides
    static UserImageApi bindUserImageApi(@AuthWriteApi Retrofit retrofit) {
        return retrofit.create(UserImageApi.class);
    }

    @Singleton
    @Provides
    //with the token: the preview is a POST, and the site's CSRF check lets one through only with it
    static ShikiEditorApi bindShikiEditorApi(@AuthCommonApi Retrofit retrofit) {
        return retrofit.create(ShikiEditorApi.class);
    }

    @Singleton
    @Provides
    static RolesApi bindCharactersApi(Retrofit retrofit) {
        return retrofit.create(RolesApi.class);
    }

    @Singleton
    @Provides
    static TopicApi bindTopicApi(@AuthCommonApi Retrofit retrofit) {
        return retrofit.create(TopicApi.class);
    }

    @Singleton
    @Provides
    static MangaApi bindMangaApi(@AuthCommonApi Retrofit retrofit) {
        return retrofit.create(MangaApi.class);
    }
}
