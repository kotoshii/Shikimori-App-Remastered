package com.gnoemes.shikimori.entity.app

import com.gnoemes.shikimori.entity.app.domain.AscentTheme
import com.gnoemes.shikimori.entity.app.domain.Theme
import com.gnoemes.shikimori.entity.app.domain.ThemeSettings
import org.joda.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ThemeSettingsTest {

    private fun settings(theme: Theme, night: Theme? = null) =
            ThemeSettings(theme, AscentTheme.ORANGE, night != null, night, LocalTime(20, 0), LocalTime(8, 0))

    @Test
    fun `turned on for the first time, the night theme is the dark one`() {
        assertEquals(Theme.DARK, settings(Theme.DEFAULT).withNight(true).nightTheme)
        assertEquals(Theme.DARK, settings(Theme.AMOLED).withNight(true).nightTheme)
    }

    @Test
    fun `with the dark main theme the night theme is amoled`() {
        assertEquals(Theme.AMOLED, settings(Theme.DARK).withNight(true).nightTheme)
    }

    @Test
    fun `off and on again brings the picked one back`() {
        val off = settings(Theme.DEFAULT, night = Theme.AMOLED).withNight(false)
        assertNull(off.nightTheme)
        assertEquals(Theme.AMOLED, off.withNight(true).nightTheme)
    }

    @Test
    fun `the night theme moves to the other dark one when the main theme takes its own`() {
        assertEquals(Theme.AMOLED, settings(Theme.DEFAULT, night = Theme.DARK).withTheme(Theme.DARK).nightTheme)
        assertEquals(Theme.DARK, settings(Theme.DEFAULT, night = Theme.AMOLED).withTheme(Theme.AMOLED).nightTheme)
    }

    @Test
    fun `another main theme leaves the night theme alone`() {
        assertEquals(Theme.AMOLED, settings(Theme.DEFAULT, night = Theme.AMOLED).withTheme(Theme.DARK).nightTheme)
        assertEquals(Theme.DARK, settings(Theme.AMOLED, night = Theme.DARK).withTheme(Theme.DEFAULT).nightTheme)
    }

    @Test
    fun `a night theme that is off stays off with every main theme`() {
        Theme.values().forEach { assertNull(settings(Theme.DEFAULT).withTheme(it).nightTheme) }
    }

    @Test
    fun `picked, turned off, taken by the main theme - on again it is the other one`() {
        val taken = settings(Theme.DEFAULT, night = Theme.DARK).withNight(false).withTheme(Theme.DARK)
        assertEquals(Theme.AMOLED, taken.withNight(true).nightTheme)
    }
}
