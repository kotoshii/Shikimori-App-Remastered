package com.gnoemes.shikimori.entity.home.presentation

import com.gnoemes.shikimori.entity.home.domain.HomeTile

/** «Сообщество» under its title: one row of the page with a grid of tiles. */
data class HomeTilesRow(val tiles: List<HomeTile>)
