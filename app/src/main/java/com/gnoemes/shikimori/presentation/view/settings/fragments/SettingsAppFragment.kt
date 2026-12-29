package com.gnoemes.shikimori.presentation.view.settings.fragments

import android.app.Activity
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.annotation.StringRes
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.data.local.preference.SettingsBackup
import com.gnoemes.shikimori.data.local.preference.SettingsSource
import com.gnoemes.shikimori.data.local.preference.UserSource
import com.gnoemes.shikimori.data.repository.common.SiteCheck
import com.gnoemes.shikimori.entity.app.domain.SettingsExtras
import com.gnoemes.shikimori.presentation.view.settings.SiteDomainDialog
import com.gnoemes.shikimori.utils.appFolder
import com.gnoemes.shikimori.utils.applySingleSchedulers
import com.gnoemes.shikimori.utils.askDownloadFolder
import com.gnoemes.shikimori.utils.askStoragePermission
import com.gnoemes.shikimori.utils.downloadFolderPicker
import com.gnoemes.shikimori.utils.navigation.startOutsideActivityForResult
import com.gnoemes.shikimori.utils.network.SiteAddress
import com.gnoemes.shikimori.utils.network.SiteChange
import com.gnoemes.shikimori.utils.pathDialog
import com.gnoemes.shikimori.utils.phonePicker
import com.gnoemes.shikimori.utils.preference
import com.gnoemes.shikimori.utils.saveDownloadFolder
import io.reactivex.Single
import io.reactivex.disposables.Disposable
import java.io.IOException
import javax.inject.Inject

/** «Приложение»: the download folder, the settings' backup, the check for updates at start, the site's domain. */
class SettingsAppFragment : BaseSettingsFragment(), BackupSheet.Callback {

    companion object {
        private const val TAG = "SettingsAppFragment"
        private const val FOLDER_REQUEST = 1
        private const val BACKUP_REQUEST = 2
    }

    @Inject
    lateinit var settingsSource: SettingsSource

    @Inject
    lateinit var settingsBackup: SettingsBackup

    @Inject
    lateinit var userSource: UserSource

    @Inject
    lateinit var siteCheck: SiteCheck

    @Inject
    lateinit var siteChange: SiteChange

    private var restoring: Disposable? = null
    private var domainDialog: SiteDomainDialog? = null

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
            BackupSheet().show(childFragmentManager, BackupSheet.TAG)
            true
        }

        preference(SettingsExtras.SITE_DOMAIN)?.setOnPreferenceClickListener {
            showDomainDialog()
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

        preference(SettingsExtras.SITE_DOMAIN)?.summary = SiteAddress.domain + "\n" + getString(R.string.settings_site_domain_summary)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            FOLDER_REQUEST -> requireContext().saveDownloadFolder(resultCode, data)
            BACKUP_REQUEST -> if (resultCode == Activity.RESULT_OK) data?.data?.let { restoreFrom(it) }
        }
    }

    override fun onDestroyView() {
        domainDialog?.dismiss()
        domainDialog = null
        super.onDestroyView()
    }

    override fun onDestroy() {
        restoring?.dispose()
        super.onDestroy()
    }

    //the row shows a saved folder by itself: showRows
    private fun changeFolder() {
        if (settingsSource.downloadFolder.isEmpty()) requireContext().askDownloadFolder(onSaved = {}, onOther = { pickFolder() })
        else pickFolder()
    }

    private fun pickFolder() {
        startOutsideActivityForResult(requireContext().downloadFolderPicker(), FOLDER_REQUEST)
    }

    private fun showDomainDialog() {
        domainDialog?.dismiss()
        domainDialog = SiteDomainDialog(requireContext(), userSource.isSignedIn(),
                check = { siteCheck.check(it).applySingleSchedulers() },
                onChange = { siteChange.moveTo(it) })
    }

    override fun onSaveBackup() = activity!!.askStoragePermission {
        try {
            settingsBackup.save()
            say(R.string.backup_saved)
        } catch (e: IOException) {
            Log.w(TAG, "cannot save the backup", e)
            say(R.string.backup_write_error)
        }
    }

    override fun onShareBackup() {
        try {
            val file = settingsBackup.fileToShare()
            val share = Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_STREAM, file)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            share.clipData = ClipData.newRawUri("", file)

            startActivity(Intent.createChooser(share, getString(R.string.common_share))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION))
        } catch (e: IOException) {
            Log.w(TAG, "cannot write the backup to share", e)
            say(R.string.backup_write_error)
        }
    }

    override fun onRestoreBackup() = activity!!.askStoragePermission {
        val found = settingsBackup.find()
        if (found == null) pickBackup()
        else requireContext().pathDialog(
                titleRes = R.string.backup_found_title,
                textRes = R.string.backup_found_message,
                path = found.absolutePath,
                confirmRes = R.string.backup_found_restore,
                onConfirm = { restoreFrom(Uri.fromFile(found)) },
                otherRes = R.string.backup_found_other,
                onOther = { pickBackup() })
    }

    //of any type: phones do not agree on the type of a .json file
    private fun pickBackup() {
        startOutsideActivityForResult(phonePicker(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("*/*"), BACKUP_REQUEST)
    }

    private fun restoreFrom(address: Uri) {
        restoring?.dispose()
        restoring = Single.fromCallable { settingsBackup.restore(address) }
                .applySingleSchedulers()
                .subscribe { result -> onRestored(result) }
    }

    private fun onRestored(result: SettingsBackup.Restored) {
        say(result.text)
        if (result != SettingsBackup.Restored.DONE) return

        //a switch keeps the value it was made with, so the rows are made again
        onCreatePreferences(null, null)
        showRows()
    }

    private fun say(@StringRes text: Int) = Toast.makeText(context, text, Toast.LENGTH_LONG).show()
}
