package com.gnoemes.shikimori.domain.topic

import com.gnoemes.shikimori.entity.topic.domain.AnimeUpdate
import com.gnoemes.shikimori.entity.topic.domain.AnimeUpdates
import io.reactivex.Single

/** «Обновления аниме»: the homepage's block and its full list. */
interface AnimeUpdatesInteractor {

    /** The newest [count]; fewer in a quiet time, when the first pages of the api do not have so many. */
    fun getNewest(count: Int): Single<List<AnimeUpdate>>

    /** A screen of the list or more, from the api's page [from] on: 1, then the last answer's [AnimeUpdates.nextPage]. */
    fun getFrom(from: Int): Single<AnimeUpdates>
}
