package com.gnoemes.shikimori.utils.date

import com.gnoemes.shikimori.utils.date.impl.DateTimeConverterImpl
import com.gnoemes.shikimori.utils.date.impl.DateTimeUtilsImpl
import org.joda.time.DateTime
import org.junit.Assert.assertEquals
import org.junit.Test
import java.lang.reflect.Proxy

/**
 * When a post was written, as its page shows it ([DateTimeConverter.convertPostTime]), and when a user was last on the site
 * ([DateTimeConverter.convertLastOnline]), at 16:30 on 20 December 2026.
 */
class DateTimeConverterTest {

    private val now = DateTime(2026, 12, 20, 16, 30)

    //the words are the resources' own: here only which of them is asked for
    private val words = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(DateTimeResourceProvider::class.java)) { _, method, args ->
        when (method.name) {
            "getMinutesAgoString" -> "${args[0]} min"
            "getHoursAgoString" -> "${args[0]} h"
            "getYesterdayTimeString" -> "yesterday, ${args[0]}"
            "getMonthOfDateString" -> "month ${args[0]}"
            "getOnlineNowString" -> "now"
            "getLastOnlineString" -> "last: ${args[0]}"
            else -> error("not expected: ${method.name}")
        }
    } as DateTimeResourceProvider

    private val dates = object : DateTimeUtils by DateTimeUtilsImpl() {
        override fun getNowDateTime(): DateTime = now
        override fun isSameYear(time: DateTime): Boolean = time.year == now.year
    }

    private val converter = DateTimeConverterImpl(words, dates)

    private fun shown(date: DateTime) = converter.convertPostTime(date)

    @Test
    fun `minutes and hours in the last day`() {
        assertEquals("0 min", shown(now.minusSeconds(20)))
        assertEquals("59 min", shown(now.minusMinutes(59)))
        assertEquals("1 h", shown(now.minusMinutes(60)))
        //yesterday by the calendar, but not a day ago yet
        assertEquals("23 h", shown(now.minusHours(24).plusMinutes(1)))
    }

    @Test
    fun `the rest of yesterday has its time`() {
        assertEquals("yesterday, 16:30", shown(now.minusHours(24)))
        assertEquals("yesterday, 00:00", shown(DateTime(2026, 12, 19, 0, 0)))
    }

    @Test
    fun `an older one has its date, with the year when it is another`() {
        assertEquals("18 month 12, 23:59", shown(DateTime(2026, 12, 18, 23, 59)))
        assertEquals("1 month 1, 09:05", shown(DateTime(2026, 1, 1, 9, 5)))
        assertEquals("29 month 1 2011, 10:56", shown(DateTime(2011, 1, 29, 10, 56)))
    }

    @Test
    fun `a post from the server's future is a new one`() {
        assertEquals("0 min", shown(now.plusMinutes(3)))
    }

    @Test
    fun `a user is online for 5 minutes, and by a clock that is behind`() {
        val online = LastOnline("now", isOnline = true)
        assertEquals(online, converter.convertLastOnline(now))
        assertEquals(online, converter.convertLastOnline(now.minusMinutes(5)))
        assertEquals(online, converter.convertLastOnline(now.plusHours(2)))
        assertEquals(LastOnline("last: 5 min", isOnline = false), converter.convertLastOnline(now.minusMinutes(5).minusMillis(1)))
    }

    @Test
    fun `a user's last visit has whole minutes and hours for 24 hours`() {
        assertEquals("last: 59 min", converter.convertLastOnline(now.minusMinutes(60).plusSeconds(1)).text)
        assertEquals("last: 1 h", converter.convertLastOnline(now.minusMinutes(60)).text)
        assertEquals("last: 1 h", converter.convertLastOnline(now.minusMinutes(119)).text)
        assertEquals("last: 23 h", converter.convertLastOnline(now.minusHours(24).plusMinutes(1)).text)
    }

    @Test
    fun `an older visit has its day, with the year when it is another`() {
        assertEquals(LastOnline("last: 19 month 12", isOnline = false), converter.convertLastOnline(now.minusHours(24)))
        assertEquals("last: 1 month 1", converter.convertLastOnline(DateTime(2026, 1, 1, 9, 5)).text)
        assertEquals("last: 31 month 12 2025", converter.convertLastOnline(DateTime(2025, 12, 31, 23, 59)).text)
        assertEquals("last: 24 month 4 2012", converter.convertLastOnline(DateTime(2012, 4, 24, 0, 0)).text)
    }
}
