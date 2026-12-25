package com.gnoemes.shikimori.presentation.view.settings.fragments

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.repository.app.AppUpdateSource
import com.gnoemes.shikimori.presentation.view.common.widget.preferences.SettingPagePreference
import com.gnoemes.shikimori.utils.preference
import javax.inject.Inject

/** The settings' first page: a row for each page. */
class SettingsFragment : BaseSettingsFragment() {

    companion object {
        //the row's key in preferences.xml
        private const val INFO_PAGE = "info_page"
    }

    @Inject
    lateinit var appUpdateSource: AppUpdateSource

    override val title: Int
        get() = R.string.more_settings

    override val preferenceScreen: Int
        get() = R.xml.preferences

    override fun showRows() {
        val update = appUpdateSource.getAvailableUpdate()

        with(preference(INFO_PAGE) as SettingPagePreference) {
            showDot(update != null)
            summary = if (update == null) getString(R.string.settings_info_summary)
            else getString(R.string.update_available_title, update.version)
        }
    }
}
