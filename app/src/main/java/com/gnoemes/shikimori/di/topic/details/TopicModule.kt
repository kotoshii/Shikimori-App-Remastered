package com.gnoemes.shikimori.di.topic.details

import com.gnoemes.shikimori.di.anime.AnimeInteractorModule
import com.gnoemes.shikimori.di.anime.AnimeRepositoryModule
import com.gnoemes.shikimori.di.anime.AnimeUtilModule
import com.gnoemes.shikimori.di.club.ClubInteractorModule
import com.gnoemes.shikimori.di.comment.CommentModule
import com.gnoemes.shikimori.di.manga.MangaInteractorModule
import com.gnoemes.shikimori.di.manga.MangaRepositoryModule
import com.gnoemes.shikimori.di.manga.MangaUtilModule
import com.gnoemes.shikimori.di.report.ReportInteractorModule
import com.gnoemes.shikimori.di.review.ReviewInteractorModule
import com.gnoemes.shikimori.di.studio.StudioUtilModule
import com.gnoemes.shikimori.di.topic.TopicInteractorModule
import com.gnoemes.shikimori.di.topic.TopicUtilModule
import com.gnoemes.shikimori.di.user.UserInteractorModule
import dagger.Module

@Module(includes = [
    TopicInteractorModule::class,
    TopicUtilModule::class,
    CommentModule::class,
    UserInteractorModule::class,
    ClubInteractorModule::class,
    ReportInteractorModule::class,
    ReviewInteractorModule::class,
    //the title a review is about
    AnimeInteractorModule::class,
    AnimeRepositoryModule::class,
    AnimeUtilModule::class,
    MangaInteractorModule::class,
    MangaRepositoryModule::class,
    MangaUtilModule::class,
    StudioUtilModule::class
])
interface TopicModule {
}