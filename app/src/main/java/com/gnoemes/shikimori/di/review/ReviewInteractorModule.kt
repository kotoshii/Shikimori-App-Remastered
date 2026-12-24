package com.gnoemes.shikimori.di.review

import com.gnoemes.shikimori.data.repository.review.ReviewRepository
import com.gnoemes.shikimori.data.repository.review.ReviewRepositoryImpl
import com.gnoemes.shikimori.domain.review.ReviewInteractor
import com.gnoemes.shikimori.domain.review.ReviewInteractorImpl
import dagger.Binds
import dagger.Module

@Module
interface ReviewInteractorModule {

    @Binds
    fun bindInteractor(interactor: ReviewInteractorImpl): ReviewInteractor

    @Binds
    fun bindRepository(repository: ReviewRepositoryImpl): ReviewRepository
}
