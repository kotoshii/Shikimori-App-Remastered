package com.gnoemes.shikimori.presentation.view.base.activity

import android.content.SharedPreferences
import android.os.Bundle
import androidx.core.app.ActivityCompat
import com.gnoemes.shikimori.utils.getThemeSharedPreferences
import com.gnoemes.shikimori.utils.setTheme
import com.gnoemes.shikimori.utils.themeHandler

/**
 * A screen in the user's theme. When the theme changes (✓ in «Оформление», a restored backup, the night theme's hours),
 * the screen is made again in the new one, as after a rotation: the user stays where they were, on the screens under it
 * too.
 */
abstract class BaseThemedActivity : MvpActivity() {

    /** False for a screen with a theme of its own. */
    protected open var applyTheme: Boolean = true

    /** False for a screen that keeps its look until it is opened again: a player, whose video would load anew. */
    protected open val followsTheme: Boolean
        get() = applyTheme

    //ActivityCompat's, since this screen can be hidden under another one: before Android 9 the plain recreate() leaves
    //such a screen paused, not stopped
    private val recreateRunnable = Runnable { ActivityCompat.recreate(this) }

    //a field, since the preferences hold their listeners weakly. It is called for each changed value, and they are saved
    //together: posted, they make the screen again once
    private val themeChangeListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        themeHandler.removeCallbacks(recreateRunnable)
        themeHandler.post(recreateRunnable)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        if (applyTheme) setTheme(recreateRunnable.takeIf { followsTheme })
        super.onCreate(savedInstanceState)
        if (followsTheme) getThemeSharedPreferences().registerOnSharedPreferenceChangeListener(themeChangeListener)
    }

    override fun onDestroy() {
        super.onDestroy()
        getThemeSharedPreferences().unregisterOnSharedPreferenceChangeListener(themeChangeListener)
        themeHandler.removeCallbacks(recreateRunnable)
    }
}
