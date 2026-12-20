package com.gnoemes.shikimori.entity.common.domain

import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class SeasonYearTest {

    //UTC: the app's Joda (android.joda) has no time-zone data off a phone
    private fun day(year: Int, month: Int, day: Int) = DateTime(year, month, day, 0, 0, DateTimeZone.UTC)

    private fun offered(year: Int, month: Int, day: Int) = SeasonYear.offeredOn(day(year, month, day)).map { it.value }

    @Test
    fun `the last month of a season offers the next one`() {
        assertEquals(listOf("winter_2027", "spring_2027"), offered(2027, 2, 10))
        assertEquals(listOf("fall_2026", "winter_2027"), offered(2026, 11, 15))
    }

    @Test
    fun `the other months offer the season before`() {
        assertEquals(listOf("summer_2026", "fall_2026"), offered(2026, 9, 1))
        assertEquals(listOf("summer_2026", "fall_2026"), offered(2026, 10, 31))
    }

    @Test
    fun `December is already the next year's winter`() {
        assertEquals(listOf("fall_2026", "winter_2027"), offered(2026, 12, 20))
        assertEquals(listOf("fall_2026", "winter_2027"), offered(2027, 1, 31))
    }

    @Test
    fun `a season goes by whole months here, by the catalog's filter from the 23rd`() {
        val date = day(2026, 12, 20)
        assertEquals("winter_2027", SeasonYear.byMonth(date).value)
        assertEquals("fall_2026", SeasonYear.of(date).value)
    }
}
