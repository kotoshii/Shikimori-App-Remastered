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

    /** «20:40» for today, [convertDayMonthTime] for another day. */
    fun convertTimeOrDay(dateTime: DateTime): String

    fun convertShortMonth(dateTime: DateTime) : String
}