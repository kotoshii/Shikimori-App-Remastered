package com.gnoemes.shikimori.presentation.view.settings.fragments

import android.content.Intent
import android.os.Bundle
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.entity.app.domain.SettingsExtras
import com.gnoemes.shikimori.utils.appFolder
import com.gnoemes.shikimori.utils.askDownloadFolder
import com.gnoemes.shikimori.utils.askStoragePermission
import com.gnoemes.shikimori.utils.downloadFolderPicker
import com.gnoemes.shikimori.utils.navigation.startOutsideActivityForResult
import com.gnoemes.shikimori.utils.preference
import com.gnoemes.shikimori.utils.saveDownloadFolder
import javax.inject.Inject

/** «Приложение»: the download folder, the settings' backup, the check for updates at start. */
class SettingsAppFragment : BaseSettingsFragment() {

    companion object {
        private const val FOLDER_REQUEST = 1
    }

    @Inject
    lateinit var settingsSource: SettingsSource

    override val title: Int
        get() = R.string.settings_app

    override val preferenceScreen: Int
        get() = R.xml.preferences_app

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        super.onCreatePreferences(savedInstanceState, rootKey)

        preference(SettingsExtras.DOWNLOAD_FOLDER)?.setOnPreferenceClickListener {
            activity!!.askStoragePermission { changeFolder() }
            true
        }

        preference(SettingsExtras.BACKUP_SETTINGS)?.setOnPreferenceClickListener {
            activity!!.askStoragePermission { BackupDialog().show(childFragmentManager, "BackupDialog") }
            true
        }
    }

    override fun showRows() {
        val folder = settingsSource.downloadFolder

        //the setting holds the folder the user picked; files go into the app's folder inside it,
        //so that is the path shown
        preference(SettingsExtras.DOWNLOAD_FOLDER)?.summary =
                if (folder.isEmpty()) getString(R.string.settings_content_download_folder_summary)
                else appFolder(folder).absolutePath + "\n" + getString(R.string.settings_content_download_folder_hint)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == FOLDER_REQUEST) requireContext().saveDownloadFolder(resultCode, data)
    }

    //the row shows a saved folder by itself: showRows
    private fun changeFolder() {
        if (settingsSource.downloadFolder.isEmpty()) requireContext().askDownloadFolder(onSaved = {}, onOther = { pickFolder() })
        else pickFolder()
    }

    private fun pickFolder() {
        startOutsideActivityForResult(requireContext().downloadFolderPicker(), FOLDER_REQUEST)
    }
}
