package com.gnoemes.shikimori.di.club

import dagger.Module

@Module(includes = [
    //the rows, and the user
    UserClubsModule::class,
    ClubInteractorModule::class
])
interface ClubsModule
