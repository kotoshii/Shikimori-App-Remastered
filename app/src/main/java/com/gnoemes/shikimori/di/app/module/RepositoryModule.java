package com.gnoemes.shikimori.di.app.module;

import com.gnoemes.shikimori.data.local.services.DownloadSource;
import com.gnoemes.shikimori.data.local.services.impl.DownloadSourceImpl;
import com.gnoemes.shikimori.data.repository.app.AppUpdateSource;
import com.gnoemes.shikimori.data.repository.app.AuthorizationRepository;
import com.gnoemes.shikimori.data.repository.app.TokenRepository;
import com.gnoemes.shikimori.data.repository.app.TokenSource;
import com.gnoemes.shikimori.data.repository.app.impl.AppUpdateSourceImpl;
import com.gnoemes.shikimori.data.repository.app.impl.AuthorizationRepositoryImpl;
import com.gnoemes.shikimori.data.repository.app.impl.TokenRepositoryImpl;
import com.gnoemes.shikimori.data.repository.app.impl.TokenSourceImpl;
import com.gnoemes.shikimori.data.repository.contest.ContestRepository;
import com.gnoemes.shikimori.data.repository.contest.ContestRepositoryImpl;
import com.gnoemes.shikimori.data.repository.download.DownloadRepository;
import com.gnoemes.shikimori.data.repository.download.DownloadRepositoryImpl;
import com.gnoemes.shikimori.data.repository.rates.RatesRepository;
import com.gnoemes.shikimori.data.repository.rates.RatesRepositoryImpl;
import com.gnoemes.shikimori.data.repository.series.smotretanime.Anime365TokenSource;
import com.gnoemes.shikimori.data.repository.series.smotretanime.Anime365TokenSourceImpl;
import com.gnoemes.shikimori.data.repository.tierlist.TierlistRepository;
import com.gnoemes.shikimori.data.repository.tierlist.TierlistRepositoryImpl;
import com.gnoemes.shikimori.data.repository.topic.AnimeUpdateRepository;
import com.gnoemes.shikimori.data.repository.topic.AnimeUpdateRepositoryImpl;
import com.gnoemes.shikimori.data.repository.topic.TopicRepository;
import com.gnoemes.shikimori.data.repository.topic.TopicRepositoryImpl;
import com.gnoemes.shikimori.data.repository.user.UserRepository;
import com.gnoemes.shikimori.data.repository.user.UserRepositoryImpl;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.Reusable;

@Module
public interface RepositoryModule {

    @Binds
    @Singleton
    TokenRepository bindTokenRepository(TokenRepositoryImpl repository);

    @Binds
    @Singleton
    TokenSource bindTokenSource(TokenSourceImpl source);

    @Binds
    @Reusable
    UserRepository bindUserRepository(UserRepositoryImpl repository);

    @Binds
    @Reusable
    RatesRepository bindRatesRepository(RatesRepositoryImpl repository);

    //for the whole app, not only the forum's screens: every presenter looks up the topic a link names
    //(LinkLookup, P8-T4)
    @Binds
    @Reusable
    TopicRepository bindTopicRepository(TopicRepositoryImpl repository);

    @Binds
    @Reusable
    AnimeUpdateRepository bindAnimeUpdateRepository(AnimeUpdateRepositoryImpl repository);

    @Binds
    @Reusable
    ContestRepository bindContestRepository(ContestRepositoryImpl repository);

    @Binds
    @Reusable
    TierlistRepository bindTierlistRepository(TierlistRepositoryImpl repository);

    @Binds
    @Reusable
    AuthorizationRepository bindAuthorizationRepository(AuthorizationRepositoryImpl repository);

    @Binds
    @Singleton
    DownloadSource bindDownloadSource(DownloadSourceImpl source);

    @Binds
    @Reusable
    DownloadRepository bindDownloadRepository(DownloadRepositoryImpl repository);

    @Binds
    @Singleton
    Anime365TokenSource bindAnime365TokenSource(Anime365TokenSourceImpl source);

    @Binds
    @Singleton
    AppUpdateSource bindAppUpdateSource(AppUpdateSourceImpl source);
}
