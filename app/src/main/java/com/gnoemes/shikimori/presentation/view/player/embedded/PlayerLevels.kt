package com.gnoemes.shikimori.presentation.view.player.embedded

import android.app.Activity
import android.media.AudioManager
import android.provider.Settings
import com.gnoemes.shikimori.utils.audioManager
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * The player's brightness and volume swipes. Each swipe starts from the real level (BUGS #36): the
 * volume keys may have changed the volume since the last swipe, and the player has no brightness of
 * its own until a swipe sets one, so the first swipe starts from the phone's.
 *
 * The brightness is set on the player's window only, but HyperOS copies it into the phone's own setting at every step,
 * and the phone would keep it after the player (seen in the phone's log, 2026-12-25). So when the player leaves the
 * screen its window goes back to the phone's level, which the phone copies too ([onPause]); the player's level comes
 * back with the player ([onResume]).
 */
class PlayerLevels(private val activity: Activity) {

    private val audio = activity.audioManager()

    //the level the last swipe set, in percent, and the phone's setting from before it; null until a swipe
    private var playerBrightness: Int? = null
    private var phoneBrightness: Int? = null

    //the level while a swipe goes on; null until its first step reads it
    private var volume: Int? = null

    /** Changes the brightness by [step] percent; the new level, 1–100. */
    fun changeBrightness(step: Int): Int {
        val phone = phoneBrightness ?: readPhoneBrightness().also { phoneBrightness = it }
        val level = ((playerBrightness ?: toPercent(phone)) + step).coerceIn(1, 100)
        playerBrightness = level
        setWindowBrightness(level / 100f)
        return level
    }

    /** Changes the volume by [step] of the system's volume steps; the new level in percent. */
    fun changeVolume(step: Int): Int {
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val level = ((volume ?: audio.getStreamVolume(AudioManager.STREAM_MUSIC)) + step).coerceIn(0, max)
        volume = level
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, level, 0)
        return if (level == 0) 0 else (level / (max * 0.01f)).roundToInt()
    }

    /** The swipe is over: the next one reads the volume again. */
    fun onSwipeEnd() {
        volume = null
    }

    /**
     * The player leaves the screen: closed, Home, a small window. Not in time when the screen is turned off: the phone no
     * longer reads the window then, and the lock screen keeps the player's level (P17-T2 Q8).
     */
    fun onPause() {
        val phone = phoneBrightness ?: return
        //the setting's 1-255 as the window's 0-1
        if (isCopiedToPhone()) setWindowBrightness(((phone - 1) / 254f).coerceIn(0f, 1f))
    }

    fun onResume() {
        val player = playerBrightness ?: return
        //the user may have changed the phone's level in the meantime
        if (!isCopiedToPhone()) phoneBrightness = readPhoneBrightness()
        setWindowBrightness(player / 100f)
    }

    //whether the phone's setting is the player's level now. When it is another one, the phone does not copy the window's,
    //or the user has moved the phone's own slider since: nothing to put back
    private fun isCopiedToPhone(): Boolean =
            playerBrightness?.let { abs(toPercent(readPhoneBrightness()) - it) <= 1 } ?: false

    private fun setWindowBrightness(level: Float) {
        activity.window.attributes = activity.window.attributes.apply { screenBrightness = level }
    }

    private fun readPhoneBrightness(): Int =
            Settings.System.getInt(activity.contentResolver, Settings.System.SCREEN_BRIGHTNESS, PHONE_DEFAULT)

    //the setting is 0-255 on most phones and not linear on newer ones, so the first swipe's start is close rather than exact
    private fun toPercent(phone: Int): Int = (phone / 2.55f).roundToInt()

    private companion object {
        //the middle of 0-255, should the phone not say
        const val PHONE_DEFAULT = 128
    }
}
