package com.gnoemes.shikimori.domain.home

import com.gnoemes.shikimori.entity.anime.domain.Anime
import io.reactivex.Single

interface OngoingsInteractor {

    /** The series of the homepage's «Сейчас на экранах», the best ranked first; others on each call. */
    fun getRandom(): Single<List<Anime>>
}
