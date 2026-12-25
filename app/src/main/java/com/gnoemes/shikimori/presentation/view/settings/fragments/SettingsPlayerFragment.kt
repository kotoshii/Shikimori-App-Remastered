package com.gnoemes.shikimori.presentation.view.settings.fragments

import android.os.Build
import android.os.Bundle
import android.text.InputType
import androidx.annotation.StringRes
import com.afollestad.materialdialogs.WhichButton
import com.afollestad.materialdialogs.actions.setActionButtonEnabled
import com.afollestad.materialdialogs.input.getInputField
import com.afollestad.materialdialogs.input.input
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.preference.PlayerSettingsSource
import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.entity.app.domain.SettingsExtras
import com.gnoemes.shikimori.entity.series.domain.PlayerType
import com.gnoemes.shikimori.presentation.view.common.fragment.ChoiceDialog
import com.gnoemes.shikimori.presentation.view.common.widget.preferences.SettingSwitchPreference
import com.gnoemes.shikimori.utils.cancelButton
import com.gnoemes.shikimori.utils.materialDialog
import com.gnoemes.shikimori.utils.preference
import com.gnoemes.shikimori.utils.prefs
import com.gnoemes.shikimori.utils.putLong
import javax.inject.Inject

/** «Плеер»: which player opens a video and how, the built-in player's small window and gestures. */
class SettingsPlayerFragment : BaseSettingsFragment() {

    @Inject
    lateinit var settingsSource: SettingsSource

    @Inject
    lateinit var playerSettings: PlayerSettingsSource

    override val title: Int
        get() = R.string.settings_player

    override val preferenceScreen: Int
        get() = R.xml.preferences_player

    /** How far a double tap or a long press skips: the setting, the seconds allowed and the text that says so. */
    private class Skip(val key: String, val seconds: IntRange, @StringRes val range: Int)

    private val doubleTap = Skip(SettingsExtras.PLAYER_FORWARD_REWIND_OFFSET, 5..30, R.string.settings_player_gestures_offset_small_range)
    private val longPress = Skip(SettingsExtras.PLAYER_FORWARD_REWIND_OFFSET_BIG, 80..180, R.string.settings_player_gestures_offset_big_range)

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        super.onCreatePreferences(savedInstanceState, rootKey)

        preference(SettingsExtras.PLAYER_TYPE)?.setOnPreferenceClickListener {
            showPlayers(it.key)
            true
        }

        //a small window needs Android 7
        preference(SettingsExtras.PLAYER_IS_AUTO_PIP)?.isVisible = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N

        preference(SettingsExtras.PLAYER_IS_FORWARD_REWIND_SLIDE)?.setOnPreferenceChangeListener { _, isOn ->
            //the row is turned off, not only the saved value: its switch would go on showing "on"
            if (isOn as Boolean) switch(SettingsExtras.PLAYER_IS_VOLUME_BRIGHTNESS_GESTURES_ENABLED).isChecked = false
            true
        }

        preference(doubleTap.key)?.setOnPreferenceClickListener {
            showSkipDialog(doubleTap, playerSettings.forwardRewindOffset)
            true
        }
        preference(longPress.key)?.setOnPreferenceClickListener {
            showSkipDialog(longPress, playerSettings.forwardRewindOffsetBig)
            true
        }
    }

    override fun showRows() {
        preference(SettingsExtras.PLAYER_TYPE)?.summary = playerNames[settingsSource.playerType.ordinal]

        //why a row cannot be used: the first reason that holds
        val noGestures = if (playerSettings.isGesturesEnabled) null else getString(R.string.settings_player_gestures_needed)
        val bySlide = noGestures
                ?: if (playerSettings.isForwardRewindSlide) getString(R.string.settings_player_gestures_offset_blocks) else null
        val noLevels = bySlide
                ?: if (playerSettings.isVolumeAndBrightnessGesturesEnabled) null else getString(R.string.settings_player_gestures_controls_needed)

        switch(SettingsExtras.PLAYER_IS_FORWARD_REWIND_SLIDE).lock(noGestures)
        showSkip(doubleTap, playerSettings.forwardRewindOffset, bySlide)
        showSkip(longPress, playerSettings.forwardRewindOffsetBig, bySlide)
        switch(SettingsExtras.PLAYER_IS_VOLUME_BRIGHTNESS_GESTURES_ENABLED).lock(bySlide)
        switch(SettingsExtras.PLAYER_IS_VOLUME_AND_BRIGHTNESS_INVERTED).lock(noLevels)
        switch(SettingsExtras.PLAYER_IS_ZOOM_PROPORTIONAL).lock(noGestures)
    }

    private fun switch(key: String) = preference(key) as SettingSwitchPreference

    private fun showSkip(skip: Skip, offset: Long, lockReason: String?) {
        val seconds = offset.toSeconds()

        with(preference(skip.key)!!) {
            isEnabled = lockReason == null
            summary = lockReason ?: resources.getQuantityString(R.plurals.settings_player_skip, seconds, seconds)
        }
    }

    private fun showSkipDialog(skip: Skip, offset: Long) {
        context!!.materialDialog().show {
            title(text = preference(skip.key)!!.title.toString())
            message(skip.range)
            input(prefill = offset.toSeconds().toString(), inputType = InputType.TYPE_CLASS_NUMBER, waitForPositiveButton = false) { dialog, text ->
                dialog.setActionButtonEnabled(WhichButton.POSITIVE, text.toString().toIntOrNull() in skip.seconds)
            }
            positiveButton(R.string.common_accept) {
                prefs().putLong(skip.key, getInputField().text.toString().toLong() * 1000)
            }
            cancelButton()
        }
    }

    //the players by name, in PlayerType's order
    private val playerNames: Array<String>
        get() = resources.getStringArray(R.array.players)

    private fun showPlayers(key: String) =
            showChoices(key, PlayerType.values().map { ChoiceDialog.Choice(it.name, playerNames[it.ordinal], it == settingsSource.playerType) })

    //the offsets are saved in milliseconds
    private fun Long.toSeconds(): Int = (this / 1000).toInt()
}
