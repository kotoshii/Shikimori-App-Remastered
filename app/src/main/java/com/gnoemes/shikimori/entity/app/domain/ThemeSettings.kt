package com.gnoemes.shikimori.entity.app.domain

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import org.joda.time.LocalTime

/** What «Оформление» sets: the theme, the accent, the night theme and its hours. */
@Parcelize
data class ThemeSettings(
        val theme: Theme,
        val accent: AscentTheme,
        val isNightOn: Boolean,
        /** The dark theme picked for the night, kept while the night theme is off; null when none was picked. */
        val nightPick: Theme?,
        val nightStart: LocalTime,
        val nightEnd: LocalTime
) : Parcelable {

    /** Null while the night theme is off. */
    val nightTheme: Theme?
        get() = nightPick.takeIf { isNightOn }

    /** A night theme that is on moves to the other dark one when the main theme takes its own. */
    fun withTheme(theme: Theme): ThemeSettings = copy(theme = theme).run { if (isNightOn) withNight(true) else this }

    /** Turned on, the night theme is the one picked before; «Тёмная» when there was none; never the main theme. */
    fun withNight(isOn: Boolean): ThemeSettings =
            if (!isOn) copy(isNightOn = false)
            else copy(isNightOn = true, nightPick = nightPick.takeIf { it != theme }
                    ?: if (theme == Theme.DARK) Theme.AMOLED else Theme.DARK)
}
