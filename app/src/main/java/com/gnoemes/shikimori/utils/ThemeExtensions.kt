package com.gnoemes.shikimori.utils

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.Handler
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.style.CharacterStyle
import android.text.style.UpdateAppearance
import androidx.annotation.ColorInt
import androidx.annotation.StyleRes
import androidx.appcompat.view.ContextThemeWrapper
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.app.domain.AscentTheme
import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.entity.app.domain.Theme
import com.gnoemes.shikimori.entity.app.domain.ThemeExtras
import org.joda.time.LocalTime
import java.util.EnumMap

/** Each theme's style - the one map; the theme settings read it backwards to save a choice. */
@get:StyleRes
val Theme.style: Int
    get() = when (this) {
        Theme.DEFAULT -> R.style.ShikimoriAppTheme_Default
        Theme.DARK -> R.style.ShikimoriAppTheme_Dark
        Theme.AMOLED -> R.style.ShikimoriAppTheme_Amoled
    }

@get:StyleRes
val AscentTheme.style: Int
    get() = when (this) {
        AscentTheme.RED -> R.style.AscentStyle_Red
        AscentTheme.ORANGE -> R.style.AscentStyle_Orange
        AscentTheme.YELLOW -> R.style.AscentStyle_Yellow
        AscentTheme.GREEN -> R.style.AscentStyle_Green
        AscentTheme.CYAN -> R.style.AscentStyle_Cyan
        AscentTheme.BLUE -> R.style.AscentStyle_Blue
        AscentTheme.PURPLE -> R.style.AscentStyle_Purple
    }

private val Context.dayTheme: Theme
    get() {
        val themeIndex = getThemeSharedPreferences().getInt(ThemeExtras.THEME_KEY, Theme.DEFAULT.index)
        return Theme.values().find { it.index == themeIndex } ?: Theme.DEFAULT
    }

/** Null when no night theme is set. */
private val Context.nightTheme: Theme?
    get() {
        val themeIndex = getThemeSharedPreferences().getInt(ThemeExtras.NIGHT_THEME_KEY, Constants.NO_ID.toInt())
        return Theme.values().find { it.index == themeIndex }
    }

/** The theme on screen now: the night theme during its hours, the day theme otherwise. */
val Context.activeTheme: Theme
    get() = nightTheme?.takeIf { isNightTime } ?: dayTheme

/** Whether the theme on screen now is a dark one - at night too, unlike [getCurrentTheme]. */
val Context.isDarkTheme: Boolean
    get() = activeTheme != Theme.DEFAULT

/** [faintTextColor] of each theme, read once: a text asks for it every time it is drawn. */
private val faintTextColors = EnumMap<Theme, Int>(Theme::class.java)

/**
 * The faint black or white (38%, `colorOnPrimaryFaint`) of the «•» dividers and the small texts on the cards. Read
 * through the theme on screen: the converters hold the application's context, whose theme is the manifest's light one.
 */
@get:ColorInt
private val Context.faintTextColor: Int
    get() = activeTheme.let { theme ->
        faintTextColors.getOrPut(theme) { ContextThemeWrapper(this, theme.style).colorAttr(R.attr.colorOnPrimaryFaint) }
    }

/**
 * This text in the faint colour of the theme on screen, taken when the text is drawn. A converter must not put a colour of
 * the theme into its text: the presenter keeps the text while the screen is made again in another theme
 * (BaseThemedActivity), and black dividers would stay on the dark one.
 */
fun String.faint(context: Context): CharSequence = SpannableString(this).apply {
    setSpan(object : CharacterStyle(), UpdateAppearance {
        override fun updateDrawState(paint: TextPaint) {
            paint.color = context.faintTextColor
        }
    }, 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
}

/** The day theme's style, the one picked in settings. */
val Context.getCurrentTheme: Int
    get() = dayTheme.style

val Context.getCurrentNightTheme: Int
    get() = nightTheme?.style ?: Constants.NO_ID.toInt()

val Context.getCurrentAscentTheme: Int
    get() {
        val themeIndex = getThemeSharedPreferences().getInt(ThemeExtras.ASCENT_KEY, AscentTheme.ORANGE.index)
        return (AscentTheme.values().find { it.index == themeIndex } ?: AscentTheme.ORANGE).style
    }

val Context.getNightThemeStartTime: LocalTime
    get() = LocalTime(getThemeSharedPreferences().getInt(ThemeExtras.NIGHT_THEME_START_KEY, LocalTime(20, 0, 0, 0).millisOfDay).toLong())

val Context.getNightThemeEndTime: LocalTime
    get() = LocalTime(getThemeSharedPreferences().getInt(ThemeExtras.NIGHT_THEME_END_KEY, LocalTime(8, 0, 0, 0).millisOfDay).toLong())

val Context.isNightTime: Boolean
    get() {
        val now = LocalTime.now()
        val startTime = getNightThemeStartTime
        val endTime = getNightThemeEndTime
        return if (startTime.isBefore(endTime)) startTime.isBeforeOrEqual(now) && now.isBeforeOrEqual(endTime)
        else startTime.isBeforeOrEqual(now) && now.isBeforeOrEqual(LocalTime(23, 59, 59, 999)) || LocalTime.MIDNIGHT.isBeforeOrEqual(now) && now.isBeforeOrEqual(endTime)
    }

fun Context.getThemeSharedPreferences(): SharedPreferences {
    return getSharedPreferences(packageName + "_theme" + "preferences", Context.MODE_PRIVATE)
}

fun Activity.setTheme(recreationRunnable: Runnable? = null) {
    setTheme(activeTheme.style)

    if (nightTheme != null) scheduleNightTheme(recreationRunnable)

    theme.applyStyle(getCurrentAscentTheme, true)

    matchSplashToTheme()
}

/** The splash theme last handed to Android in this process, so it is told once, not on every screen. */
private var splashTheme: Int? = null

/**
 * Android 12+ draws its splash before any app code runs, from the manifest's theme, whose splash follows the
 * phone's dark mode (`splash_background`). It can be told to use another theme for the next starts, and keeps
 * that: paper for the light theme, night for the dark ones - always one of the two, as the manifest's would follow
 * the phone and flash paper before a dark app. With the scheduled night theme the splash shows the theme the app
 * last applied. A restore from recent apps ignores this choice and follows the phone (themes.xml, Base); so does
 * the splash before Android 12 (launch_screen).
 */
private fun Activity.matchSplashToTheme() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val style = if (isDarkTheme) R.style.ShikimoriAppTheme_Launch_Night else R.style.ShikimoriAppTheme_Launch_Paper
    if (style == splashTheme) return
    splashScreen.setSplashScreenTheme(style)
    splashTheme = style
}

val themeHandler: Handler by lazy { Handler() }

fun Activity.scheduleNightTheme(runnable: Runnable?) {
    if (runnable == null) return
    val now = LocalTime.now()
    val startTime = getNightThemeStartTime
    val endTime = getNightThemeEndTime
    val lastDayTime = LocalTime(23, 59, 59, 999)
    val delayMills =
            if (isNightTime) {
                if (endTime.isBefore(now)) lastDayTime.millisOfDay - now.millisOfDay + endTime.millisOfDay
                else endTime.millisOfDay - now.millisOfDay
            } else {
                if (startTime.isBefore(now)) lastDayTime.millisOfDay - now.millisOfDay + startTime.millisOfDay
                else startTime.millisOfDay - now.millisOfDay
            }
    themeHandler.postDelayed(runnable, delayMills.toLong())
}

fun Context.wrapTheme(@StyleRes style: Int): ContextThemeWrapper {
    val baseWrap = ContextThemeWrapper(this, style)
    return ContextThemeWrapper(baseWrap, activeTheme.style)
}