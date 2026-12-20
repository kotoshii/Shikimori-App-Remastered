package com.gnoemes.shikimori.entity.home.presentation

import com.gnoemes.shikimori.entity.search.presentation.SearchItem

/** «Сейчас на экранах» under its title: one row of the page with the catalog's cards side by side. */
data class OngoingsRow(val cards: List<SearchItem>)

/** The same row while its block loads. */
object OngoingsSkeletonRow
