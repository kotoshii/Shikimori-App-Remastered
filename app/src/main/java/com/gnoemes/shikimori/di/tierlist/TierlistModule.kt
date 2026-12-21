package com.gnoemes.shikimori.di.tierlist

import com.gnoemes.shikimori.di.search.SearchInteractorModule
import com.gnoemes.shikimori.di.search.SearchRepositoryModule
import com.gnoemes.shikimori.di.search.SearchUtilModule
import com.gnoemes.shikimori.di.topic.TopicInteractorModule
import com.gnoemes.shikimori.di.user.UserInteractorModule
import dagger.Module

@Module(includes = [
    TopicInteractorModule::class,
    //the user's statuses for the posters
    SearchRepositoryModule::class,
    SearchInteractorModule::class,
    SearchUtilModule::class,
    UserInteractorModule::class
])
interface TierlistModule
