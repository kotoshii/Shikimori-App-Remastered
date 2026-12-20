package com.gnoemes.shikimori.di.topic.updates

import com.gnoemes.shikimori.domain.topic.AnimeUpdatesInteractor
import com.gnoemes.shikimori.domain.topic.AnimeUpdatesInteractorImpl
import dagger.Binds
import dagger.Module

@Module
interface AnimeUpdatesModule {

    @Binds
    fun bindInteractor(interactor: AnimeUpdatesInteractorImpl): AnimeUpdatesInteractor
}
