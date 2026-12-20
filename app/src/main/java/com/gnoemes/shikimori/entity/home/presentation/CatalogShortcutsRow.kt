package com.gnoemes.shikimori.entity.home.presentation

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import com.gnoemes.shikimori.entity.common.domain.FilterItem
import com.gnoemes.shikimori.entity.common.domain.Type

/** «Каталог» under its title: one row of the page with a line of chips for each kind of title. */
data class CatalogShortcutsRow(val lines: List<Line>) {

    /** The shortcuts to [type]'s catalog, all in one colour. */
    data class Line(val type: Type, @StringRes val title: Int, @ColorRes val color: Int, val shortcuts: List<Shortcut>)

    /** A chip that opens the catalog with one filter; the chip's [text] is not the filter's own label («Онгоинги», «Онгоинг»). */
    data class Shortcut(val text: String, val filter: FilterItem)
}
