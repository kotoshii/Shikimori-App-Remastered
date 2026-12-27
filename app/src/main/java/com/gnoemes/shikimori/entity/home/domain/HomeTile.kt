package com.gnoemes.shikimori.entity.home.domain

/** The tiles of the homepage's «Сообщество», in their order. [sitePath]: the page of the site that the tile opens. */
enum class HomeTile(val sitePath: String? = null) {
    FORUM,
    COLLECTIONS,
    CRITIQUES,
    ARTICLES,
    CONTESTS,
    TIERLISTS,
    RECOMMENDATIONS("/recommendations"),
    TOP_ANIME("/animes/top")
}
