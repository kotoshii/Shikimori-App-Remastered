package com.gnoemes.shikimori.presentation.view.settings.fragments

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.preference.UserSource
import com.gnoemes.shikimori.entity.app.domain.SettingsExtras
import com.gnoemes.shikimori.presentation.view.common.widget.preferences.SettingSwitchPreference
import com.gnoemes.shikimori.utils.preference
import javax.inject.Inject

/** «Контент»: the names' language, 18+. */
class SettingsContentFragment : BaseSettingsFragment() {

    @Inject
    lateinit var userSource: UserSource

    override val title: Int
        get() = R.string.settings_content

    override val preferenceScreen: Int
        get() = R.xml.preferences_content

    override fun showRows() {
        //a guest sees no 18+ whatever is saved (SettingsSource.allowR18Content), so the switch is drawn off
        val reason = if (userSource.isSignedIn()) null else getString(R.string.settings_guest)
        (preference(SettingsExtras.ALLOW_R18_CONTENT) as SettingSwitchPreference).lock(reason, drawOff = true)
    }
}
