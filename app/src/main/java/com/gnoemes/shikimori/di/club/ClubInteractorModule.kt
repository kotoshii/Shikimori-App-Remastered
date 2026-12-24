package com.gnoemes.shikimori.di.club

import com.gnoemes.shikimori.data.repository.club.ClubRepository
import com.gnoemes.shikimori.data.repository.club.ClubRepositoryImpl
import com.gnoemes.shikimori.domain.club.ClubInteractor
import com.gnoemes.shikimori.domain.club.ClubInteractorImpl
import dagger.Binds
import dagger.Module

@Module
interface ClubInteractorModule {

    @Binds
    fun bindInteractor(interactor: ClubInteractorImpl): ClubInteractor

    @Binds
    fun bindRepository(repository: ClubRepositoryImpl): ClubRepository
}
