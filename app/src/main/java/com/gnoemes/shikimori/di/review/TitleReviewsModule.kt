package com.gnoemes.shikimori.di.review

import com.gnoemes.shikimori.di.topic.TopicInteractorModule
import com.gnoemes.shikimori.di.topic.TopicUtilModule
import com.gnoemes.shikimori.di.user.UserInteractorModule
import dagger.Module

@Module(includes = [
    ReviewInteractorModule::class,
    //a review is a topic too: whether the user ignores it
    TopicInteractorModule::class,
    TopicUtilModule::class,
    UserInteractorModule::class
])
interface TitleReviewsModule
