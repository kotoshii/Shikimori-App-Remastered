package com.gnoemes.shikimori.presentation.view.base.activity

import android.content.SharedPreferences
import android.os.Bundle
import androidx.core.app.ActivityCompat
import com.gnoemes.shikimori.utils.ThemeLook
import com.gnoemes.shikimori.utils.getThemeSharedPreferences
import com.gnoemes.shikimori.utils.scheduleNightTheme
import com.gnoemes.shikimori.utils.setTheme
import com.gnoemes.shikimori.utils.themeHandler
import com.gnoemes.shikimori.utils.themeLook

/**
 * A screen in the user's theme. When its look changes (a tap in «Оформление», a restored backup, the night theme's
 * hours), the screen is made again in the new one, as after a rotation: the user stays where they were, on the screens
 * under it too.
 */
abstract class BaseThemedActivity : MvpActivity() {

    /** False for a screen with a theme of its own. */
    protected open var applyTheme: Boolean = true

    /** False for a screen that keeps its look until it is opened again: a player, whose video would load anew. */
    protected open val followsTheme: Boolean
        get() = applyTheme

    /** What this screen was made in. */
    private lateinit var look: ThemeLook

    private val matchThemeRunnable = Runnable { matchTheme() }

    //a field, since the preferences hold their listeners weakly. It is called for each changed value, and they are saved
    //together: posted, they make the screen again once
    private val themeChangeListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        themeHandler.removeCallbacks(matchThemeRunnable)
        themeHandler.post(matchThemeRunnable)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        if (applyTheme) {
            look = themeLook
            setTheme(look)
        }
        super.onCreate(savedInstanceState)
        if (followsTheme) {
            getThemeSharedPreferences().registerOnSharedPreferenceChangeListener(themeChangeListener)
            scheduleNightTheme(matchThemeRunnable)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        getThemeSharedPreferences().unregisterOnSharedPreferenceChangeListener(themeChangeListener)
        themeHandler.removeCallbacks(matchThemeRunnable)
    }

    /**
     * Not every change is seen: the night theme turned on in the day, or its hours, only move the timer.
     *
     * ActivityCompat's recreate, since this screen can be hidden under another one: before Android 9 the plain one leaves
     * such a screen paused, not stopped.
     */
    private fun matchTheme() {
        if (themeLook != look) ActivityCompat.recreate(this)
        else scheduleNightTheme(matchThemeRunnable)
    }
}
