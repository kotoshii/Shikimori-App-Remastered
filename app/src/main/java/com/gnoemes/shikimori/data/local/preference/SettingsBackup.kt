package com.gnoemes.shikimori.data.local.preference

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.annotation.StringRes
import androidx.core.content.FileProvider
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.app.domain.Constants
import com.gnoemes.shikimori.entity.app.domain.SettingsExtras
import com.gnoemes.shikimori.entity.app.domain.ThemeExtras
import com.gnoemes.shikimori.entity.common.domain.Type
import com.gnoemes.shikimori.utils.appFolder
import com.gnoemes.shikimori.utils.getDefaultSharedPreferences
import com.gnoemes.shikimori.utils.getThemeSharedPreferences
import com.gnoemes.shikimori.utils.phoneDownloadFolder
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import javax.inject.Inject

/**
 * The settings backup file: what it holds, where it is saved and how it is read back. [KEYS] is the one list - a key
 * is saved and restored only if it is here, so a new setting is added here once, and caches, the
 * account and the Anime365 token never reach the file.
 *
 * Restoring an older file still works: it holds more keys (caches and so on), and those are skipped.
 */
class SettingsBackup @Inject constructor(
        private val context: Context
) {

    private enum class Kind { BOOLEAN, INT, LONG, STRING, STRING_SET }

    private class Key(val name: String, val kind: Kind, val isTheme: Boolean = false)

    /** How a restore ended, and what the user is told. */
    enum class Restored(@StringRes val text: Int) {
        DONE(R.string.backup_read_success),
        NO_SETTINGS(R.string.backup_empty_file),
        NOT_JSON(R.string.backup_not_json),
        FAILED(R.string.backup_read_error)
    }

    companion object {
        private const val TAG = "SettingsBackup"
        private const val EXTENSION = ".json"

        //a backup is a few KB; the file the user picks can be a film
        private const val MAX_BYTES = 10 * 1024 * 1024

        private val KEYS = listOf(
                Key(ThemeExtras.THEME_KEY, Kind.INT, isTheme = true),
                Key(ThemeExtras.ASCENT_KEY, Kind.INT, isTheme = true),
                Key(ThemeExtras.NIGHT_THEME_KEY, Kind.INT, isTheme = true),
                Key(ThemeExtras.NIGHT_THEME_START_KEY, Kind.INT, isTheme = true),
                Key(ThemeExtras.NIGHT_THEME_END_KEY, Kind.INT, isTheme = true),

                Key(SettingsExtras.IS_ROMADZI_NAMING, Kind.BOOLEAN),
                Key(SettingsExtras.ALLOW_R18_CONTENT, Kind.BOOLEAN),
                Key(SettingsExtras.ALT_SOURCE_BY_DEFAULT, Kind.BOOLEAN),
                Key(SettingsExtras.DOWNLOAD_FOLDER, Kind.STRING),
                Key(SettingsExtras.IS_AUTO_INCREMENT, Kind.BOOLEAN),
                Key(SettingsExtras.IS_AUTO_STATUS, Kind.BOOLEAN),
                Key(SettingsExtras.TRANSLATION_TYPE, Kind.STRING),
                Key(SettingsExtras.PLAYER_TYPE, Kind.STRING),
                Key(SettingsExtras.IS_REMEMBER_PLAYER, Kind.BOOLEAN),
                Key(SettingsExtras.IS_USE_LOCAL_TRANSLATION_SETTINGS, Kind.BOOLEAN),
                Key(SettingsExtras.IS_BEST_EXTERNAL_QUALITY, Kind.BOOLEAN),
                Key(SettingsExtras.RATE_SWIPE_TO_LEFT_ACTION, Kind.STRING),
                Key(SettingsExtras.RATE_SWIPE_TO_RIGHT_ACTION, Kind.STRING),
                Key(SettingsExtras.HIDE_ANIME_365, Kind.BOOLEAN),
                Key(SettingsExtras.CHECK_UPDATES_ON_START, Kind.BOOLEAN),
                Key(SettingsExtras.MANUAL_HOSTINGS, Kind.STRING_SET),
                Key(SettingsExtras.HIDDEN_HOSTINGS, Kind.STRING_SET),

                Key(SettingsExtras.PLAYER_IS_GESTURES_ENABLED, Kind.BOOLEAN),
                Key(SettingsExtras.PLAYER_IS_VOLUME_BRIGHTNESS_GESTURES_ENABLED, Kind.BOOLEAN),
                Key(SettingsExtras.PLAYER_IS_VOLUME_AND_BRIGHTNESS_INVERTED, Kind.BOOLEAN),
                Key(SettingsExtras.PLAYER_IS_FORWARD_REWIND_SLIDE, Kind.BOOLEAN),
                Key(SettingsExtras.PLAYER_IS_OPEN_LANDSCAPE, Kind.BOOLEAN),
                Key(SettingsExtras.PLAYER_FORWARD_REWIND_OFFSET, Kind.LONG),
                Key(SettingsExtras.PLAYER_FORWARD_REWIND_OFFSET_BIG, Kind.LONG),
                Key(SettingsExtras.PLAYER_IS_ZOOM_PROPORTIONAL, Kind.BOOLEAN),
                Key(SettingsExtras.PLAYER_IS_AUTO_PIP, Kind.BOOLEAN),

                Key(SettingsExtras.CHRONOLOGY_TYPE, Kind.INT),
                Key(SettingsExtras.CATALOG_COLUMNS, Kind.INT),
                Key(SettingsExtras.CATALOG_SHOW_TYPE, Kind.BOOLEAN),
                Key(SettingsExtras.CATALOG_SHOW_STATUS, Kind.BOOLEAN),
                Key(SettingsExtras.CATALOG_SHOW_COUNT, Kind.BOOLEAN),
                Key(SettingsExtras.CATALOG_SHOW_SCORE, Kind.BOOLEAN),
                Key(SettingsExtras.CATALOG_SHOW_NAME, Kind.BOOLEAN),
                Key(SettingsExtras.CATALOG_SHOW_YEAR, Kind.BOOLEAN),
                Key(SettingsExtras.CATALOG_SEARCH_AS_YOU_TYPE, Kind.BOOLEAN),
                Key(SettingsExtras.HOME_AUTO_REFRESH_ON, Kind.BOOLEAN),
                Key(SettingsExtras.HOME_AUTO_REFRESH, Kind.STRING),
                Key(SettingsExtras.HOME_EPISODE_UPDATES, Kind.BOOLEAN),
                Key(SettingsExtras.SORT_KEY_PART + "_${Type.ANIME.name}", Kind.INT),
                Key(SettingsExtras.SORT_KEY_PART + "_${Type.MANGA.name}", Kind.INT),
                Key(SettingsExtras.ORDER_KEY_PART + "_${Type.ANIME.name}", Kind.BOOLEAN),
                Key(SettingsExtras.ORDER_KEY_PART + "_${Type.MANGA.name}", Kind.BOOLEAN)
        )
    }

    private val prefs: SharedPreferences
        get() = context.getDefaultSharedPreferences()

    private val themePrefs: SharedPreferences
        get() = context.getThemeSharedPreferences()

    private val chosenFolder: String
        get() = prefs.getString(SettingsExtras.DOWNLOAD_FOLDER, "").orEmpty()

    /** Saves the file into the app's folder, beside the downloads; in Download while no folder is set. */
    @Throws(IOException::class)
    fun save() {
        val folder = appFolder(chosenFolder.ifEmpty { phoneDownloadFolder })
        //creates the folder if needed
        writePrivate().copyTo(File(folder, Constants.BACKUP_FILE_NAME), overwrite = true)
    }

    /** The file's address for another app. */
    @Throws(IOException::class)
    fun fileToShare(): Uri = FileProvider.getUriForFile(context, context.packageName + ".provider", writePrivate())

    /** The backup in the places the app saves it to. */
    fun find(): File? {
        val folders = listOf(chosenFolder, phoneDownloadFolder).filter { it.isNotEmpty() }

        //the app's folder first, where backups are saved now, then the folders themselves,
        //where 0.10.6 and older saved theirs under the old name, so such a backup is still found
        return (folders.map { File(appFolder(it), Constants.BACKUP_FILE_NAME) } +
                folders.map { File(it, Constants.OLD_BACKUP_FILE_NAME) })
                .firstOrNull { it.exists() }
    }

    /**
     * Restores the settings from the file at [address]: the one [find] found, or any file the user picked. Not for the
     * main thread: a file in a cloud is downloaded while it is read.
     */
    fun restore(address: Uri): Restored =
            try {
                when {
                    //with no name given, what is in the file decides
                    nameOf(address)?.endsWith(EXTENSION, ignoreCase = true) == false -> Restored.NOT_JSON
                    restore(read(address)) == 0 -> Restored.NO_SETTINGS
                    else -> Restored.DONE
                }
            } catch (e: Exception) {
                Log.w(TAG, "cannot restore from $address", e)
                Restored.FAILED
            }

    private fun nameOf(address: Uri): String? =
            context.contentResolver.query(address, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { row ->
                if (row.moveToFirst()) row.getString(0) else null
            }

    private fun read(address: Uri): String {
        val file = context.contentResolver.openInputStream(address) ?: throw IOException("nothing to read at $address")
        return String(file.use { it.readAll() })
    }

    //counted while it is read, since not every file says its size
    private fun InputStream.readAll(): ByteArray {
        val bytes = ByteArrayOutputStream()
        val part = ByteArray(DEFAULT_BUFFER_SIZE)
        while (true) {
            val count = read(part)
            if (count < 0) return bytes.toByteArray()
            bytes.write(part, 0, count)
            if (bytes.size() > MAX_BYTES) throw IOException("too big for a settings backup")
        }
    }

    private fun writePrivate(): File = File(context.filesDir, Constants.BACKUP_FILE_NAME).apply { writeText(toJson()) }

    /** The settings that are set, as the file's JSON. */
    private fun toJson(): String {
        val stored = prefs.all
        val storedTheme = themePrefs.all
        val values = KEYS
                .mapNotNull { key -> (if (key.isTheme) storedTheme else stored)[key.name]?.let { key.name to it } }
                .toMap()
        return Gson().toJson(values)
    }

    /** Restores every known key the JSON holds with the right type; returns how many. */
    private fun restore(json: String): Int {
        val mapType = object : TypeToken<Map<String, Any?>>() {}.type
        val gson = GsonBuilder().registerTypeAdapter(mapType, MapDeserializerDoubleAsIntFix()).create()
        val values: Map<String, Any?> = gson.fromJson(json, mapType) ?: return 0

        val editor = prefs.edit()
        val themeEditor = themePrefs.edit()
        var restored = 0

        KEYS.forEach { key ->
            val value = values[key.name] ?: return@forEach
            val target = if (key.isTheme) themeEditor else editor
            if (target.put(key, value)) restored++
        }

        editor.apply()
        themeEditor.apply()
        return restored
    }

    /** False when the file's value does not have the key's type. */
    private fun SharedPreferences.Editor.put(key: Key, value: Any): Boolean {
        when (key.kind) {
            Kind.BOOLEAN -> putBoolean(key.name, value as? Boolean ?: return false)
            Kind.INT -> putInt(key.name, (value as? Number)?.toInt() ?: return false)
            Kind.LONG -> putLong(key.name, (value as? Number)?.toLong() ?: return false)
            Kind.STRING -> putString(key.name, value as? String ?: return false)
            //Gson writes a set as a JSON array, which reads back as a list
            Kind.STRING_SET -> putStringSet(key.name, (value as? List<*>)?.filterIsInstance<String>()?.toSet() ?: return false)
        }
        return true
    }
}
