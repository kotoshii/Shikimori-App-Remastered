package com.gnoemes.shikimori.entity.home.domain

import org.joda.time.DateTime

/** How old «Главная» can be when it shows before it loads again by itself. */
enum class HomeAutoRefresh(private val minutes: Int?) {
    MINUTES_15(15),
    MINUTES_30(30),
    HOUR_1(60),
    HOURS_3(180),
    NEVER(null);

    fun isOutdated(loadedAt: DateTime, now: DateTime): Boolean {
        if (minutes == null) return false
        //a time that has not come yet: the phone's clock was set back
        return loadedAt.isAfter(now) || loadedAt.plusMinutes(minutes).isBefore(now)
    }
}
