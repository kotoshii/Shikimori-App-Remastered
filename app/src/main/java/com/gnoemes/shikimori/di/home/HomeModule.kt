package com.gnoemes.shikimori.di.home

import com.gnoemes.shikimori.di.search.SearchInteractorModule
import com.gnoemes.shikimori.di.search.SearchRepositoryModule
import com.gnoemes.shikimori.di.search.SearchUtilModule
import com.gnoemes.shikimori.di.topic.TopicInteractorModule
import com.gnoemes.shikimori.di.topic.TopicUtilModule
import com.gnoemes.shikimori.di.topic.updates.AnimeUpdatesModule
import com.gnoemes.shikimori.di.user.UserInteractorModule
import com.gnoemes.shikimori.domain.home.LastActivityInteractor
import com.gnoemes.shikimori.domain.home.LastActivityInteractorImpl
import com.gnoemes.shikimori.domain.home.OngoingsInteractor
import com.gnoemes.shikimori.domain.home.OngoingsInteractorImpl
import dagger.Binds
import dagger.Module

@Module(includes = [
    SearchRepositoryModule::class,
    SearchInteractorModule::class,
    SearchUtilModule::class,
    TopicUtilModule::class,
    TopicInteractorModule::class,
    AnimeUpdatesModule::class,
    UserInteractorModule::class
])
interface HomeModule {

    @Binds
    fun bindOngoingsInteractor(interactor: OngoingsInteractorImpl): OngoingsInteractor

    @Binds
    fun bindLastActivityInteractor(interactor: LastActivityInteractorImpl): LastActivityInteractor
}
