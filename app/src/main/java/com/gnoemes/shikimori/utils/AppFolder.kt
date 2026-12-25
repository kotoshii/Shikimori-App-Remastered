package com.gnoemes.shikimori.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Environment
import android.provider.DocumentsContract
import android.util.Log
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.entity.app.domain.SettingsExtras
import com.kotlinpermissions.KotlinPermissions
import java.io.File

/**
 * Where the app saves its files: a `Shikigami` folder inside the one chosen in settings, so a
 * shared folder such as Android's Downloads does not get an "anime" and a "screenshots" that say
 * nothing about which app made them. A chosen folder that already has that name is used as it is
 * rather than nested.
 */
fun appFolder(chosen: String): File {
    val folder = File(chosen)

    return if (folder.name.equals(Constants.APP_FOLDER_NAME, ignoreCase = true)) folder
    else File(folder, Constants.APP_FOLDER_NAME)
}

/** Asks for the storage permissions that saving and reading files need, then runs [onAccepted]. */
fun FragmentActivity.askStoragePermission(onAccepted: () -> Unit) {
    KotlinPermissions.with(this)
            .permissions(Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE)
            .onAccepted { onAccepted() }
            .ask()
}

/** Android's own Download folder: offered first for the files, and the backup's place while no folder is set. */
val phoneDownloadFolder: String
    get() = publicFolder(Environment.DIRECTORY_DOWNLOADS)

/**
 * Asks where to save on the first download, when no folder is set. Offers Download at once, since from Android 12 the
 * picker does not let the user pick Download itself, only a folder inside it.
 *
 * @param onSaved the offered folder is saved now
 * @param onOther the user wants another one: the screen opens [downloadFolderPicker]
 */
fun Context.askDownloadFolder(onSaved: () -> Unit, onOther: () -> Unit) {
    pathDialog(
            titleRes = R.string.download_folder_ask_title,
            textRes = R.string.download_folder_ask_message,
            path = appFolder(phoneDownloadFolder).absolutePath,
            confirmRes = R.string.download_folder_ask_confirm,
            onConfirm = {
                getDefaultSharedPreferences().putString(SettingsExtras.DOWNLOAD_FOLDER, phoneDownloadFolder)
                onSaved()
            },
            otherRes = R.string.download_folder_ask_other,
            onOther = onOther)
}

/**
 * Android's own folder picker. The screen starts it for an answer and gives the answer to [saveDownloadFolder].
 *
 * It opens on the app's own folder, not on the chosen one around it: that one is often Download, where Android 12 and
 * newer turn the picker's button off. Android 7 and older open it where it was last.
 */
fun Context.downloadFolderPicker(): Intent {
    val chosen = getDefaultSharedPreferences().getString(SettingsExtras.DOWNLOAD_FOLDER, "").orEmpty()
            .ifEmpty { phoneDownloadFolder }
    val opensOn = listOf(appFolder(chosen), File(chosen), File(phoneDownloadFolder)).firstOrNull { it.isDirectory }

    return phonePicker(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
        opensOn?.let { pickerFolderId(it.absolutePath, phoneMemory) }?.let { id ->
            putExtra(DocumentsContract.EXTRA_INITIAL_URI, DocumentsContract.buildDocumentUri(MEMORY_PROVIDER, id))
        }
    }
}

/**
 * Takes the answer of [downloadFolderPicker]: saves the folder, or says that the app cannot save there.
 *
 * @return whether a folder was saved; it was not when the user left the picker without one
 */
fun Context.saveDownloadFolder(resultCode: Int, answer: Intent?): Boolean {
    val address = answer?.data
    if (resultCode != Activity.RESULT_OK || address == null) return false

    val path = pickedFolderPath(address.authority, DocumentsContract.getTreeDocumentId(address),
            phoneMemory, publicFolder(Environment.DIRECTORY_DOCUMENTS), phoneDownloadFolder)
    if (path == null || !File(path).canWrite()) {
        Log.w(TAG, "cannot save to $address, path $path")
        Toast.makeText(this, R.string.download_folder_refused, Toast.LENGTH_LONG).show()
        return false
    }

    getDefaultSharedPreferences().putString(SettingsExtras.DOWNLOAD_FOLDER, path)
    return true
}

/** Android's own picker, of a folder or of a file ([action]), with the phone's memory in its list. */
fun phonePicker(action: String): Intent = Intent(action).putExtra(SHOW_ADVANCED, true)

/**
 * The path of a folder picked in Android's picker, which answers with an address: the app writes its files by path.
 *
 * @param provider who gave the address
 * @param id the folder's id there
 * @param memory the phone's own memory; [documents] and [downloads] are its folders
 * @return null for a folder with no path, as in a cloud
 */
fun pickedFolderPath(provider: String?, id: String, memory: String, documents: String, downloads: String): String? {
    val start = id.substringBefore(':')
    val rest = id.substringAfter(':', "")

    return when (provider) {
        MEMORY_PROVIDER -> {
            val root = when (start) {
                "primary" -> memory
                "home" -> documents
                //an SD card, by its name
                else -> "$STORAGE$start"
            }
            if (rest.isEmpty()) root else "$root/$rest"
        }
        //the list's own «Загрузки»
        DOWNLOADS_PROVIDER -> when {
            id == "downloads" -> downloads
            start == "raw" -> rest
            else -> null
        }
        else -> null
    }
}

/** The other way round: the id Android's picker knows the folder at [path] by; null when it is not in the phone's storage. */
fun pickerFolderId(path: String, memory: String): String? = when {
    path == memory || path.startsWith("$memory/") -> "primary:" + path.removePrefix(memory).removePrefix("/")
    path.startsWith(STORAGE) -> path.removePrefix(STORAGE).let { it.substringBefore('/') + ":" + it.substringAfter('/', "") }
    else -> null
}

private val phoneMemory: String
    get() = Environment.getExternalStorageDirectory().absolutePath

private fun publicFolder(name: String): String = Environment.getExternalStoragePublicDirectory(name).absolutePath

private const val TAG = "AppFolder"
private const val STORAGE = "/storage/"
private const val MEMORY_PROVIDER = "com.android.externalstorage.documents"
private const val DOWNLOADS_PROVIDER = "com.android.providers.downloads.documents"

//not in Android's public api: without it the phone's memory is missing from Android 8's list
private const val SHOW_ADVANCED = "android.content.extra.SHOW_ADVANCED"
