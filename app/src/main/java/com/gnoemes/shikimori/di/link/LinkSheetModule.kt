package com.gnoemes.shikimori.di.link

import com.gnoemes.shikimori.di.search.SearchInteractorModule
import com.gnoemes.shikimori.di.search.SearchRepositoryModule
import com.gnoemes.shikimori.di.search.SearchUtilModule
import dagger.Module

/** The link sheet (P15-T1): it searches as the catalog does. */
@Module(includes = [
    SearchRepositoryModule::class,
    SearchInteractorModule::class,
    SearchUtilModule::class
])
interface LinkSheetModule
