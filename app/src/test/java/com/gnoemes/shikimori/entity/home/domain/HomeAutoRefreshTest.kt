package com.gnoemes.shikimori.entity.home.domain

import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeAutoRefreshTest {

    private val now = DateTime(2026, 12, 20, 20, 40, DateTimeZone.UTC)

    @Test
    fun `old only after the chosen time`() {
        assertFalse(HomeAutoRefresh.HOUR_1.isOutdated(now, now))
        assertFalse(HomeAutoRefresh.HOUR_1.isOutdated(now.minusMinutes(60), now))
        assertTrue(HomeAutoRefresh.HOUR_1.isOutdated(now.minusMinutes(61), now))
        assertFalse(HomeAutoRefresh.HOURS_8.isOutdated(now.minusHours(7), now))
        assertFalse(HomeAutoRefresh.DAY_1.isOutdated(now.minusHours(23), now))
        assertTrue(HomeAutoRefresh.DAY_1.isOutdated(now.minusHours(25), now))
    }

    @Test
    fun `a time that has not come yet is old`() {
        assertTrue(HomeAutoRefresh.HOURS_3.isOutdated(now.plusMinutes(1), now))
    }
}
