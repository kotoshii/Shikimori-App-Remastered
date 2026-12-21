package com.gnoemes.shikimori.di.topic

import com.gnoemes.shikimori.domain.tierlist.TierlistInteractor
import com.gnoemes.shikimori.domain.tierlist.TierlistInteractorImpl
import com.gnoemes.shikimori.domain.topic.ContentTopicsInteractor
import com.gnoemes.shikimori.domain.topic.ContentTopicsInteractorImpl
import com.gnoemes.shikimori.domain.topic.TopicInteractor
import com.gnoemes.shikimori.domain.topic.TopicInteractorImpl
import dagger.Binds
import dagger.Module

@Module
interface TopicInteractorModule {

    @Binds
    fun bindInteractor(interactor : TopicInteractorImpl) : TopicInteractor

    @Binds
    fun bindContentInteractor(interactor: ContentTopicsInteractorImpl): ContentTopicsInteractor

    @Binds
    fun bindTierlistInteractor(interactor: TierlistInteractorImpl): TierlistInteractor
}