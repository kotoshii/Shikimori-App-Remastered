package com.gnoemes.shikimori.utils.date.impl

import com.gnoemes.shikimori.entity.common.domain.SearchConstants
import com.gnoemes.shikimori.entity.common.domain.SeasonYear
import com.gnoemes.shikimori.utils.date.DateTimeConverter
import com.gnoemes.shikimori.utils.date.DateTimeResourceProvider
import com.gnoemes.shikimori.utils.date.DateTimeUtils
import com.gnoemes.shikimori.utils.date.LastOnline
import com.gnoemes.shikimori.utils.firstUpperCase
import org.joda.time.*
import org.joda.time.format.DateTimeFormat
import javax.inject.Inject

//TODO shitty code, refactor sometime
class DateTimeConverterImpl @Inject constructor(
        private val resourceProvider: DateTimeResourceProvider,
        private val dateUtils: DateTimeUtils
) : DateTimeConverter {

    override fun convertCalendarDateToString(dateTime: DateTime?): String {
        val dateFormatter = DateTimeFormat.forPattern("d MMMM")
        val weekFormatter = DateTimeFormat.forPattern("EEEE")

        return when {
            dateUtils.isToday(dateTime) -> String.format(resourceProvider.calendarDateFormat, resourceProvider.todayMessage, dateFormatter.print(dateTime))
            dateUtils.isTomorrow(dateTime) -> String.format(resourceProvider.calendarDateFormat, resourceProvider.tomorrowMessage, dateFormatter.print(dateTime))
            else -> String.format(resourceProvider.calendarDateFormat, weekFormatter.print(dateTime).firstUpperCase(), dateFormatter.print(dateTime).firstUpperCase())
        }
    }

    override fun convertAnimeSeasonToString(dateTime: DateTime?): String =
            dateTime?.let { convertSeasonToString(SeasonYear.of(it)) } ?: "xxx"

    override fun convertSeasonToString(season: SeasonYear): String {
        val name = when (season.season) {
            SearchConstants.SEASONS.WINTER -> resourceProvider.winterString
            SearchConstants.SEASONS.SPRING -> resourceProvider.springString
            SearchConstants.SEASONS.SUMMER -> resourceProvider.summerString
            SearchConstants.SEASONS.FALL -> resourceProvider.fallString
        }
        return "$name ${season.year}"
    }

    override fun convertToFullHumanDateString(dateTime: DateTime?): String? {
        if (dateTime == null) {
            return null
        }

        val dateFormatter = DateTimeFormat.forPattern("dd MMMM yyyy")
        return dateFormatter.print(dateTime)
    }

    override fun convertDateAgoToString(actionDate: DateTime): String {
        val gap = Gap(dateUtils.nowDateTime, actionDate)
        return when {
            dateUtils.isToday(actionDate) ->
                if (gap.hours == 0) resourceProvider.getMinutesAgoString(gap.minutes)
                else resourceProvider.getHoursAgoString(gap.hours)
            gap.months == 0 -> resourceProvider.getDaysAgoString(gap.days)
            gap.years == 0 -> resourceProvider.getMonthsAgoString(gap.months)
            else -> resourceProvider.getYearsAgoString(gap.years)
        }
    }

    /** How far [date] is from [now], in each unit, without the sign. */
    private class Gap(now: DateTime, date: DateTime) {
        val minutes = Math.abs(Minutes.minutesBetween(now, date).minutes)
        val hours = Math.abs(Hours.hoursBetween(now, date).hours)
        val days = Math.abs(Days.daysBetween(now, date).days)
        val months = Math.abs(Months.monthsBetween(now, date).months)
        val years = Math.abs(Years.yearsBetween(now, date).years)
    }

    override fun convertDayMonthTime(dateTime: DateTime): String = "${convertDayMonth(dateTime)}, ${convertTime(dateTime)}"

    private fun convertDayMonth(dateTime: DateTime): String {
        val month = resourceProvider.getMonthOfDateString(dateTime.monthOfYear)
        val year = if (dateUtils.isSameYear(dateTime)) "" else " ${dateTime.year}"
        return "${dateTime.dayOfMonth} $month$year"
    }

    override fun convertPostTime(dateTime: DateTime): String {
        val now = dateUtils.nowDateTime
        //a phone's clock can be behind the server's
        val minutes = Minutes.minutesBetween(dateTime, now).minutes.coerceAtLeast(0)
        return convertLastDay(minutes) ?: when {
            dateUtils.isSameDay(dateTime, now.minusDays(1)) -> resourceProvider.getYesterdayTimeString(convertTime(dateTime))
            else -> convertDayMonthTime(dateTime)
        }
    }

    override fun convertLastOnline(dateTime: DateTime): LastOnline {
        //a phone's clock can be behind the server's: a time to come is now too
        val gap = Duration(dateTime, dateUtils.nowDateTime)
        if (gap.millis <= ONLINE_MILLIS) return LastOnline(resourceProvider.onlineNowString, isOnline = true)
        val time = convertLastDay(gap.standardMinutes.toInt()) ?: convertDayMonth(dateTime)
        return LastOnline(resourceProvider.getLastOnlineString(time), isOnline = false)
    }

    /** «5 минут назад», «2 часа назад»; null for more than 24 hours ago. */
    private fun convertLastDay(minutes: Int): String? = when {
        minutes < 60 -> resourceProvider.getMinutesAgoString(minutes)
        minutes < 24 * 60 -> resourceProvider.getHoursAgoString(minutes / 60)
        else -> null
    }

    override fun convertTimeOrDay(dateTime: DateTime): String =
            if (dateUtils.isToday(dateTime)) convertTime(dateTime) else convertDayMonthTime(dateTime)

    private fun convertTime(dateTime: DateTime): String = DateTimeFormat.forPattern("HH:mm").print(dateTime)

    override fun convertShortMonth(dateTime: DateTime): String = resourceProvider.getMonthString(dateTime.monthOfYear)

    private companion object {
        //the site's own rule for «сейчас на сайте»
        const val ONLINE_MILLIS = 5 * 60 * 1000L
    }
}