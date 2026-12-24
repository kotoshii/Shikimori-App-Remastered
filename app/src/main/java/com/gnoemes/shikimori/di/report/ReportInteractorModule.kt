package com.gnoemes.shikimori.di.report

import com.gnoemes.shikimori.data.repository.report.ReportRepository
import com.gnoemes.shikimori.data.repository.report.ReportRepositoryImpl
import com.gnoemes.shikimori.domain.report.ReportInteractor
import com.gnoemes.shikimori.domain.report.ReportInteractorImpl
import dagger.Binds
import dagger.Module

@Module
interface ReportInteractorModule {

    @Binds
    fun bindInteractor(interactor: ReportInteractorImpl): ReportInteractor

    @Binds
    fun bindRepository(repository: ReportRepositoryImpl): ReportRepository
}
