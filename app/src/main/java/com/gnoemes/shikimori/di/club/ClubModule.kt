package com.gnoemes.shikimori.di.club

import com.gnoemes.shikimori.di.comment.CommentModule
import com.gnoemes.shikimori.di.search.SearchUtilModule
import com.gnoemes.shikimori.di.topic.TopicInteractorModule
import com.gnoemes.shikimori.di.topic.TopicUtilModule
import dagger.Module

@Module(includes = [
    //the club's logo and rules, and the user
    UserClubsModule::class,
    ClubInteractorModule::class,
    TopicInteractorModule::class,
    TopicUtilModule::class,
    CommentModule::class,
    //the cards of the titles
    SearchUtilModule::class
])
interface ClubModule
