package com.gnoemes.shikimori.entity.home.domain

import org.joda.time.DateTime

/** How old «Главная» can be when it shows before it loads again by itself. */
enum class HomeAutoRefresh(private val hours: Int) {
    HOUR_1(1),
    HOURS_3(3),
    HOURS_8(8),
    DAY_1(24);

    //a time that has not come yet is old too: the phone's clock was set back
    fun isOutdated(loadedAt: DateTime, now: DateTime): Boolean =
            loadedAt.isAfter(now) || loadedAt.plusHours(hours).isBefore(now)
}
