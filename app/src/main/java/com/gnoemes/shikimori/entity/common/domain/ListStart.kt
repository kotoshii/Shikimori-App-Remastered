package com.gnoemes.shikimori.entity.common.domain

/** The first [items] of a list, for a block of a page. [total]: how many the whole list has; null when it is not known. */
data class ListStart<out T>(val items: List<T>, val total: Int?) {

    fun <R> map(transform: (List<T>) -> List<R>): ListStart<R> = ListStart(transform(items), total)

    companion object {

        /** The first [count] of [rows], a page of [pageSize] at most: only a page that is not full tells how many there are. */
        fun <T> ofPage(rows: List<T>, pageSize: Int, count: Int): ListStart<T> =
                ListStart(rows.take(count), rows.size.takeIf { it < pageSize })
    }
}
