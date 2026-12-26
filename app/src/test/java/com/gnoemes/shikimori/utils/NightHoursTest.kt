package com.gnoemes.shikimori.utils

import org.joda.time.DateTimeZone
import org.joda.time.LocalTime
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** The night theme's hours: a save and a read give the same hour in any zone (P17-T5; they moved by the zone's offset). */
class NightHoursTest {

    private lateinit var zone: DateTimeZone

    @Before
    fun keepZone() {
        zone = DateTimeZone.getDefault()
    }

    @After
    fun putZoneBack() = DateTimeZone.setDefault(zone)

    @Test
    fun `an hour comes back as it was saved`() {
        (-11..14).forEach { offset ->
            DateTimeZone.setDefault(DateTimeZone.forOffsetHours(offset))
            (0..23).map { LocalTime(it, 30) }.forEach { hour ->
                assertEquals("offset $offset", hour, nightHourFromSaved(hour.toSavedNightHour()))
            }
        }
    }

    @Test
    fun `an hour saved by an older version keeps its meaning`() {
        DateTimeZone.setDefault(DateTimeZone.forOffsetHours(3))
        //21:00 picked in Moscow was saved as 18:00 UTC
        val saved = LocalTime(18, 0).millisOfDay
        assertEquals(LocalTime(21, 0), nightHourFromSaved(saved))
        assertEquals(saved, LocalTime(21, 0).toSavedNightHour())
    }
}
