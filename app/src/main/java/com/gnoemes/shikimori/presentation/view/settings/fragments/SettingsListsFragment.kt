package com.gnoemes.shikimori.presentation.view.settings.fragments

import android.os.Bundle
import androidx.annotation.StringRes
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.data.local.preference.UserSource
import com.gnoemes.shikimori.entity.app.domain.SettingsExtras
import com.gnoemes.shikimori.entity.rates.domain.RateSwipeAction
import com.gnoemes.shikimori.presentation.view.common.fragment.ChoiceDialog
import com.gnoemes.shikimori.presentation.view.common.widget.preferences.SettingSwitchPreference
import com.gnoemes.shikimori.utils.preference
import javax.inject.Inject

/** «Списки»: the automatic marks, what a swipe on a title in the list does. */
class SettingsListsFragment : BaseSettingsFragment() {

    @Inject
    lateinit var settingsSource: SettingsSource

    @Inject
    lateinit var userSource: UserSource

    override val title: Int
        get() = R.string.settings_lists

    override val preferenceScreen: Int
        get() = R.xml.preferences_lists

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        super.onCreatePreferences(savedInstanceState, rootKey)

        preference(SettingsExtras.RATE_SWIPE_TO_LEFT_ACTION)?.setOnPreferenceClickListener {
            showSwipeActions(it.key, settingsSource.rateSwipeToLeftAction)
            true
        }
        preference(SettingsExtras.RATE_SWIPE_TO_RIGHT_ACTION)?.setOnPreferenceClickListener {
            showSwipeActions(it.key, settingsSource.rateSwipeToRightAction)
            true
        }
    }

    override fun showRows() {
        //nothing is marked for a guest, so both switches are drawn off; the login is the reason that shows first
        val guest = if (userSource.isSignedIn()) null else getString(R.string.settings_guest)
        val manual = if (settingsSource.isAutoIncrement) null else getString(R.string.settings_statuses_auto_status_manual)

        (preference(SettingsExtras.IS_AUTO_INCREMENT) as SettingSwitchPreference).lock(guest, drawOff = true)
        (preference(SettingsExtras.IS_AUTO_STATUS) as SettingSwitchPreference).lock(guest ?: manual, drawOff = guest != null)

        preference(SettingsExtras.RATE_SWIPE_TO_LEFT_ACTION)?.setSummary(settingsSource.rateSwipeToLeftAction.labelRes)
        preference(SettingsExtras.RATE_SWIPE_TO_RIGHT_ACTION)?.setSummary(settingsSource.rateSwipeToRightAction.labelRes)
    }

    private fun showSwipeActions(key: String, current: RateSwipeAction) =
            showChoices(key, RateSwipeAction.values().map { ChoiceDialog.Choice(it.name, getString(it.labelRes), it == current) })

    @get:StringRes
    private val RateSwipeAction.labelRes: Int
        get() = when (this) {
            RateSwipeAction.INCREMENT -> R.string.rate_swipe_increment
            RateSwipeAction.CHANGE -> R.string.rate_swipe_change
            RateSwipeAction.ON_HOLD -> R.string.rate_swipe_hold
            RateSwipeAction.DROP -> R.string.rate_swipe_drop
            RateSwipeAction.DISABLED -> R.string.rate_swipe_disabled
        }
}
