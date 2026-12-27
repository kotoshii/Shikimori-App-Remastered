package com.gnoemes.shikimori.di.contest

import com.gnoemes.shikimori.domain.contest.ContestInteractor
import com.gnoemes.shikimori.domain.contest.ContestInteractorImpl
import dagger.Binds
import dagger.Module

@Module
interface ContestInteractorModule {

    @Binds
    fun bindInteractor(interactor: ContestInteractorImpl): ContestInteractor
}
