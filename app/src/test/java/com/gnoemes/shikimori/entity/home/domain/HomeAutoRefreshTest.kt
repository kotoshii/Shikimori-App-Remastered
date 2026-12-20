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
        assertFalse(HomeAutoRefresh.MINUTES_30.isOutdated(now, now))
        assertFalse(HomeAutoRefresh.MINUTES_30.isOutdated(now.minusMinutes(30), now))
        assertTrue(HomeAutoRefresh.MINUTES_30.isOutdated(now.minusMinutes(31), now))
        assertFalse(HomeAutoRefresh.HOURS_3.isOutdated(now.minusMinutes(179), now))
    }

    @Test
    fun `a time that has not come yet is old`() {
        assertTrue(HomeAutoRefresh.HOURS_3.isOutdated(now.plusMinutes(1), now))
    }

    @Test
    fun `never`() {
        assertFalse(HomeAutoRefresh.NEVER.isOutdated(now.minusYears(1), now))
        assertFalse(HomeAutoRefresh.NEVER.isOutdated(now.plusYears(1), now))
    }
}
