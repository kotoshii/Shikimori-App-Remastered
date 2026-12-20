package com.gnoemes.shikimori.data.repository.topic

import com.gnoemes.shikimori.entity.common.domain.Page
import com.gnoemes.shikimori.entity.topic.domain.AnimeUpdate
import io.reactivex.Single

interface AnimeUpdateRepository {

    /**
     * The titles that were announced, have started or have ended, and the new episodes if the user wants them
     * (`HomeSettings.showEpisodes`), the newest first. [page] is the api's, whose rows are mostly new episodes: without those,
     * what is left of it can be few rows or none, also before the last page.
     */
    fun getPage(page: Int): Single<Page<AnimeUpdate>>
}
