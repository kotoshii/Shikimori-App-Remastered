package com.gnoemes.shikimori.utils.date

import com.gnoemes.shikimori.entity.common.domain.SeasonYear
import org.joda.time.DateTime

interface DateTimeConverter {

    fun convertCalendarDateToString(dateTime: DateTime?): String

    fun convertAnimeSeasonToString(dateTime: DateTime?): String

    /** «Зима 2027». */
    fun convertSeasonToString(season: SeasonYear): String

    fun convertToFullHumanDateString(dateTime: DateTime?): String?

    fun convertDateAgoToString(actionDate: DateTime): String

    /** «12 нояб., 19:46», and with the year when it is not this one: «3 янв. 2025, 23:01». */
    fun convertDayMonthTime(dateTime: DateTime): String

    /**
     * When a topic's post or a comment was written, on its own page: «5 часов назад» in the last 24 hours, «вчера, 21:59» for
     * the rest of yesterday, then [convertDayMonthTime]. The cards of the lists keep [convertDateAgoToString].
     */
    fun convertPostTime(dateTime: DateTime): String

    /** «20:40» for today, [convertDayMonthTime] for another day. */
    fun convertTimeOrDay(dateTime: DateTime): String

    /**
     * When a user was last on the site: «сейчас на сайте» in the last 5 minutes, «в сети: 2 часа назад» in the last 24 hours,
     * then «в сети: 13 нояб.», with the year when it is not this one.
     */
    fun convertLastOnline(dateTime: DateTime): LastOnline

    fun convertShortMonth(dateTime: DateTime) : String
}