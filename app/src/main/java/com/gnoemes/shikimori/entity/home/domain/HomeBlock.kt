package com.gnoemes.shikimori.entity.home.domain

/**
 * The blocks of the homepage that load data, in their order, which is also the order of their requests. «Каталог» and
 * «Сообщество», which load none, stand between those with [isAboveCatalog] and the rest, which load after them.
 */
enum class HomeBlock(val isAboveCatalog: Boolean = false) {
    ONGOINGS(isAboveCatalog = true),
    ACTIVITY(isAboveCatalog = true),
    NEWS,
    HOT_TOPICS,
    UPDATES,
    CONTENT
}
