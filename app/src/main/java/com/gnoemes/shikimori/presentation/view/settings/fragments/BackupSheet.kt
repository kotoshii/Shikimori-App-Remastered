package com.gnoemes.shikimori.presentation.view.settings.fragments

import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.presentation.view.common.fragment.ActionSheet

/** The «Резервная копия настроек» sheet. It closes on a tap, so the page that opened it does the work. */
class BackupSheet : ActionSheet() {

    companion object {
        const val TAG = "BackupSheet"
    }

    private val callback: Callback?
        get() = parentFragment as? Callback

    override val title: String
        get() = getString(R.string.settings_backup_title)

    override fun rows(): List<Row> = listOf(
            Row(getString(R.string.backup_save), getString(R.string.backup_save_hint), R.drawable.ic_local_storage,
                    onClick = { callback?.onSaveBackup() }),
            Row(getString(R.string.backup_share), icon = R.drawable.ic_sharing,
                    onClick = { callback?.onShareBackup() }),
            Row(getString(R.string.backup_restore), icon = R.drawable.ic_history,
                    onClick = { callback?.onRestoreBackup() })
    )

    interface Callback {
        fun onSaveBackup()
        fun onShareBackup()
        fun onRestoreBackup()
    }
}
