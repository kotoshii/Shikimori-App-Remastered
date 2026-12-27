package com.gnoemes.shikimori.di.contest

import com.gnoemes.shikimori.di.topic.TopicInteractorModule
import dagger.Module

@Module(includes = [
    ContestInteractorModule::class,
    //the topic where a contest is discussed
    TopicInteractorModule::class
])
interface ContestModule
