package com.gnoemes.shikimori.di.tierlist

import com.gnoemes.shikimori.di.search.FilterModule
import com.gnoemes.shikimori.di.search.SearchUtilModule
import com.gnoemes.shikimori.di.topic.list.TopicListModule
import dagger.Module

@Module(includes = [
    //the cards, and the user
    TopicListModule::class,
    //the query, and the filter sheet's lists read ahead
    SearchUtilModule::class,
    FilterModule::class
])
interface TierlistsModule
